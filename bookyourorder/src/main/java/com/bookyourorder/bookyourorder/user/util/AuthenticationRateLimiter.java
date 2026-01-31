package com.bookyourorder.bookyourorder.user.util;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * Rate limiter to prevent brute force attacks on authentication endpoints
 * Limits login/OTP attempts per IP address
 */
@Component
@Slf4j
public class AuthenticationRateLimiter {
    
    private final int maxLoginAttempts = 5;        // Max login attempts
    private final int maxOtpAttempts = 3;          // Max OTP verification attempts
    private final LoadingCache<String, Integer> loginAttemptCache;
    private final LoadingCache<String, Integer> otpAttemptCache;
    
    public AuthenticationRateLimiter() {
        super();
        
        // Cache for login attempts - expires after 15 minutes
        loginAttemptCache = CacheBuilder.newBuilder()
            .expireAfterWrite(15, TimeUnit.MINUTES)
            .build(new CacheLoader<String, Integer>() {
                @Override
                public Integer load(String key) {
                    return 0;
                }
            });
        
        // Cache for OTP attempts - expires after 10 minutes
        otpAttemptCache = CacheBuilder.newBuilder()
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .build(new CacheLoader<String, Integer>() {
                @Override
                public Integer load(String key) {
                    return 0;
                }
            });
    }
    
    /**
     * Check if IP has exceeded login attempt limit
     */
    public boolean isLoginLimitExceeded(String ipAddress) {
        try {
            int attempts = loginAttemptCache.get(ipAddress);
            return attempts >= maxLoginAttempts;
        } catch (ExecutionException e) {
            log.error("Error checking login rate limit for IP: {}", ipAddress, e);
            return false;
        }
    }
    
    /**
     * Record a failed login attempt
     */
    public void recordFailedLogin(String ipAddress) {
        try {
            int attempts = loginAttemptCache.get(ipAddress);
            loginAttemptCache.put(ipAddress, attempts + 1);
            log.warn("Failed login attempt for IP: {} (Attempt: {})", ipAddress, attempts + 1);
        } catch (ExecutionException e) {
            log.error("Error recording failed login for IP: {}", ipAddress, e);
        }
    }
    
    /**
     * Clear login attempts for IP after successful login
     */
    public void clearLoginAttempts(String ipAddress) {
        loginAttemptCache.invalidate(ipAddress);
        log.info("Cleared login attempts for IP: {}", ipAddress);
    }
    
    /**
     * Check if IP has exceeded OTP attempt limit
     */
    public boolean isOtpLimitExceeded(String ipAddress) {
        try {
            int attempts = otpAttemptCache.get(ipAddress);
            return attempts >= maxOtpAttempts;
        } catch (ExecutionException e) {
            log.error("Error checking OTP rate limit for IP: {}", ipAddress, e);
            return false;
        }
    }
    
    /**
     * Record a failed OTP verification attempt
     */
    public void recordFailedOtp(String ipAddress) {
        try {
            int attempts = otpAttemptCache.get(ipAddress);
            otpAttemptCache.put(ipAddress, attempts + 1);
            log.warn("Failed OTP attempt for IP: {} (Attempt: {})", ipAddress, attempts + 1);
        } catch (ExecutionException e) {
            log.error("Error recording failed OTP for IP: {}", ipAddress, e);
        }
    }
    
    /**
     * Clear OTP attempts for IP after successful verification
     */
    public void clearOtpAttempts(String ipAddress) {
        otpAttemptCache.invalidate(ipAddress);
        log.info("Cleared OTP attempts for IP: {}", ipAddress);
    }
    
    /**
     * Get current login attempts for IP
     */
    public int getLoginAttempts(String ipAddress) {
        try {
            return loginAttemptCache.get(ipAddress);
        } catch (ExecutionException e) {
            log.error("Error getting login attempts for IP: {}", ipAddress, e);
            return 0;
        }
    }
    
    /**
     * Get current OTP attempts for IP
     */
    public int getOtpAttempts(String ipAddress) {
        try {
            return otpAttemptCache.get(ipAddress);
        } catch (ExecutionException e) {
            log.error("Error getting OTP attempts for IP: {}", ipAddress, e);
            return 0;
        }
    }
}
