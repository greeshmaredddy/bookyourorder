package com.bookyourorder.bookyourorder.user.service;

import com.bookyourorder.bookyourorder.config.AppProperties;
import com.bookyourorder.bookyourorder.user.dto.AuthResponse;
import com.bookyourorder.bookyourorder.user.dto.CreateAdminRequest;
import com.bookyourorder.bookyourorder.user.dto.UserDto;
import com.bookyourorder.bookyourorder.user.entity.OtpLog;
import com.bookyourorder.bookyourorder.user.entity.OtpAttempt;
import com.bookyourorder.bookyourorder.user.entity.User;
import com.bookyourorder.bookyourorder.user.entity.UserRole;
import com.bookyourorder.bookyourorder.user.exception.InvalidOtpException;
import com.bookyourorder.bookyourorder.user.exception.OtpExpiredException;
import com.bookyourorder.bookyourorder.user.exception.OtpSendException;
import com.bookyourorder.bookyourorder.user.exception.RateLimitExceededException;
import com.bookyourorder.bookyourorder.user.repository.OtpLogRepository;
import com.bookyourorder.bookyourorder.user.repository.OtpAttemptRepository;
import com.bookyourorder.bookyourorder.user.repository.UserRepository;
import com.bookyourorder.bookyourorder.user.util.JwtTokenUtil;
import com.bookyourorder.bookyourorder.user.util.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final OtpLogRepository otpLogRepository;
    private final OtpAttemptRepository otpAttemptRepository;
    private final AppProperties appProperties;
    private final JwtTokenUtil jwtTokenUtil;
    private final RateLimiter rateLimiter;
    private final SmsService smsService;
    
    /**
     * Send OTP to phone number
     */
    public AuthResponse sendOtp(String phoneNumber) {
        try {
            // Trim and validate phone number
            phoneNumber = phoneNumber.trim();
            
            // Check if user exists - require signup first if not registered
            Optional<User> userOpt = userRepository.findByPhoneNumber(phoneNumber);
            if (userOpt.isEmpty()) {
                return new AuthResponse(
                    false,
                    "User not found. Please sign up first to get OTP.",
                    null,
                    null
                );
            }
            
            // Check rate limiting
            if (!rateLimiter.isOtpRequestAllowed(phoneNumber)) {
                throw new RateLimitExceededException("Too many OTP requests. Please try again later.");
            }
            
            // Generate OTP
            String otp = generateOtp();
            
            // Create OTP log entry
            OtpLog otpLog = new OtpLog();
            otpLog.setPhoneNumber(phoneNumber);
            otpLog.setOtp(otp);
            otpLog.setIsUsed(false);
            otpLogRepository.save(otpLog);
            
            // Send OTP via SMS to mobile
            boolean smsSent = smsService.sendOtp(phoneNumber, otp);
            
            if (smsSent) {
                log.info("OTP sent successfully to phone: {}", phoneNumber);
                return new AuthResponse(
                    true,
                    "OTP sent successfully to " + phoneNumber,
                    null,
                    null
                );
            } else {
                log.warn("Failed to send OTP SMS to phone: {}", phoneNumber);
                throw new OtpSendException("Failed to send OTP. Please try again.");
            }
        } catch (RateLimitExceededException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error sending OTP: ", e);
            throw new OtpSendException("Failed to send OTP. Please try again.");
        }
    }
    
    /**
     * Verify OTP and login/register user
     */
    @Transactional
    public AuthResponse verifyOtp(String phoneNumber, String otp) {
        try {
            // Trim inputs
            phoneNumber = phoneNumber.trim();
            otp = otp.trim();
            
            // Check if OTP has exceeded max attempts
            checkOtpAttemptLimit(phoneNumber);
            
            // Find OTP log
            Optional<OtpLog> otpLogOpt = otpLogRepository
                .findByPhoneNumberAndOtpAndIsUsedFalse(phoneNumber, otp);
            
            if (otpLogOpt.isEmpty()) {
                // Increment failed attempt count
                int remainingAttempts = incrementOtpAttempt(phoneNumber);
                
                if (remainingAttempts <= 0) {
                    // Invalidate the OTP after 5 attempts
                    throw new InvalidOtpException("Too many failed attempts. Please request a new OTP.");
                }
                
                throw new InvalidOtpException("Invalid OTP provided. " + remainingAttempts + " attempts remaining.");
            }
            
            OtpLog otpLog = otpLogOpt.get();
            
            // Check if OTP is expired
            if (LocalDateTime.now().isAfter(otpLog.getExpiresAt())) {
                incrementOtpAttempt(phoneNumber);
                throw new OtpExpiredException("OTP has expired. Please request a new OTP.");
            }
            
            // Mark OTP as used
            otpLog.setIsUsed(true);
            otpLog.setUsedAt(LocalDateTime.now());
            otpLogRepository.save(otpLog);
            
            // Clear OTP attempts on successful verification
            otpAttemptRepository.deleteByPhoneNumber(phoneNumber);
            
            // Reset rate limit
            rateLimiter.resetRateLimit(phoneNumber);
            
            // Find existing user (should already exist from signup or login)
            Optional<User> userOpt = userRepository.findByPhoneNumber(phoneNumber);
            if (userOpt.isEmpty()) {
                throw new InvalidOtpException("User not found. Please signup first.");
            }
            
            User user = userOpt.get();
            user.setUpdatedAt(LocalDateTime.now());
            user = userRepository.save(user);
            
            // Generate JWT token with role
            String token = jwtTokenUtil.generateToken(user.getId(), user.getPhoneNumber(), user.getRole().getCode());
            
            UserDto userDto = new UserDto(
                user.getId(),
                user.getPhoneNumber(),
                user.getName(),
                user.getEmail(),
                user.getRole()
            );
            
            log.info("User logged in successfully: {}", phoneNumber);
            
            return new AuthResponse(
                true,
                "Login successful",
                token,
                userDto
            );
        } catch (InvalidOtpException | OtpExpiredException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error verifying OTP: ", e);
            throw new InvalidOtpException("Failed to verify OTP. Please try again.");
        }
    }
    
    /**
     * Check if phone number has exceeded max OTP attempts
     * Returns remaining attempts
     */
    private Integer incrementOtpAttempt(String phoneNumber) {
        Optional<OtpAttempt> attemptOpt = otpAttemptRepository.findByPhoneNumber(phoneNumber);
        
        OtpAttempt attempt;
        if (attemptOpt.isPresent()) {
            attempt = attemptOpt.get();
            attempt.setAttemptCount(attempt.getAttemptCount() + 1);
        } else {
            attempt = new OtpAttempt();
            attempt.setPhoneNumber(phoneNumber);
            attempt.setAttemptCount(1);
        }
        
        attempt.setLastAttemptAt(LocalDateTime.now());
        attempt.setUpdatedAt(LocalDateTime.now());
        
        otpAttemptRepository.save(attempt);
        
        // Return remaining attempts (will be 0 or negative if limit exceeded)
        Integer remainingAttempts = appProperties.getOtp().getMaxAttempts() - attempt.getAttemptCount();
        
        log.debug("OTP verification failed for {}. Attempts: {}/{}", 
            phoneNumber, attempt.getAttemptCount(), appProperties.getOtp().getMaxAttempts());
        
        return remainingAttempts;
    }
    
    /**
     * Check if phone number has exceeded max OTP attempts for current OTP
     */
    private void checkOtpAttemptLimit(String phoneNumber) {
        Optional<OtpAttempt> attemptOpt = otpAttemptRepository.findByPhoneNumber(phoneNumber);
        
        if (attemptOpt.isPresent()) {
            OtpAttempt attempt = attemptOpt.get();
            
            // If attempts already exceeded, user must request new OTP
            if (attempt.getAttemptCount() >= appProperties.getOtp().getMaxAttempts()) {
                throw new InvalidOtpException("Too many failed attempts. Please request a new OTP.");
            }
        }
    }
    /**
     * Signup with name and phone number - saves user and sends OTP
     * Then user verifies with verifyOtp method
     */
    public AuthResponse signup(String name, String phoneNumber) {
        try {
            // Trim inputs
            name = name.trim();
            phoneNumber = phoneNumber.trim();
            
            // Check if user already exists
            Optional<User> userOpt = userRepository.findByPhoneNumber(phoneNumber);
            if (userOpt.isPresent()) {
                throw new InvalidOtpException("User already exists with this phone number. Please use login instead.");
            }
            
            // Save user immediately with name and phone number
            User user = new User();
            user.setPhoneNumber(phoneNumber);
            user.setName(name);
            user.setIsActive(true);
            userRepository.save(user);
            
            log.info("User created for signup: {}", phoneNumber);
            
            // Send OTP
            return sendOtp(phoneNumber);
        } catch (RateLimitExceededException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error during signup: ", e);
            throw e;
        }
    }

    /**
     * Create a new ADMIN user (Only SUPER_ADMIN can call this)
     * Admins are restaurant owners/managers who can manage menus and orders
     */
    @Transactional
    public AuthResponse createAdmin(CreateAdminRequest request) {
        try {
            String phoneNumber = request.getPhoneNumber().trim();
            String email = request.getEmail().trim();
            String name = request.getName().trim();
            
            // Check if user already exists
            Optional<User> existingUser = userRepository.findByPhoneNumber(phoneNumber);
            if (existingUser.isPresent()) {
                return new AuthResponse(
                    false,
                    "User already exists with this phone number.",
                    null,
                    null
                );
            }
            
            // Create new admin user
            User admin = new User();
            admin.setPhoneNumber(phoneNumber);
            admin.setEmail(email);
            admin.setName(name);
            admin.setRole(UserRole.ADMIN);  // Set role as ADMIN
            admin.setIsActive(true);
            admin.setCreatedAt(LocalDateTime.now());
            admin.setUpdatedAt(LocalDateTime.now());
            
            admin = userRepository.save(admin);
            log.info("New ADMIN created: {} ({})", phoneNumber, email);
            
            // Create UserDto response
            UserDto userDto = new UserDto(
                admin.getId(),
                admin.getPhoneNumber(),
                admin.getName(),
                admin.getEmail(),
                admin.getRole()
            );
            
            return new AuthResponse(
                true,
                "Admin account created successfully. Phone: " + phoneNumber,
                null,
                userDto
            );
        } catch (Exception e) {
            log.error("Error creating admin: ", e);
            return new AuthResponse(
                false,
                "Failed to create admin account. Please try again.",
                null,
                null
            );
        }
    }

    /**
     * Generate a 4-digit OTP
     */
    private String generateOtp() {
        Random random = new Random();
        int otp = 1000 + random.nextInt(9000);
        return String.valueOf(otp);
    }
}
