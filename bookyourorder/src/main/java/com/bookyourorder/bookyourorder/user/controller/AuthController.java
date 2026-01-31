package com.bookyourorder.bookyourorder.user.controller;

import com.bookyourorder.bookyourorder.config.AppProperties;
import com.bookyourorder.bookyourorder.user.dto.AuthResponse;
import com.bookyourorder.bookyourorder.user.dto.CreateAdminRequest;
import com.bookyourorder.bookyourorder.user.dto.SendOtpRequest;
import com.bookyourorder.bookyourorder.user.dto.VerifyOtpRequest;
import com.bookyourorder.bookyourorder.user.dto.SignupRequest;
import com.bookyourorder.bookyourorder.user.service.AuthService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("${app.api.version}/auth")
@CrossOrigin(origins = "*")
@Slf4j
public class AuthController {
    
    private final AuthService authService;
    private final AppProperties appProperties;
    
    public AuthController(AuthService authService, AppProperties appProperties) {
        this.authService = authService;
        this.appProperties = appProperties;
    }
    
    /**
     * Send OTP to phone number
     * POST /api/v1/auth/send-otp
     */
    @PostMapping("/send-otp")
    public ResponseEntity<AuthResponse> sendOtp(@Valid @RequestBody SendOtpRequest request) {
        log.info("Send OTP request for phone: {}", request.getPhoneNumber());
        AuthResponse response = authService.sendOtp(request.getPhoneNumber());
        return ResponseEntity.ok(response);
    }
    
    /**
     * Verify OTP and login
     * POST /api/v1/auth/verify-otp
     */
    @PostMapping("/verify-otp")
    public ResponseEntity<AuthResponse> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        log.info("Verify OTP request for phone: {}", request.getPhoneNumber());
        AuthResponse response = authService.verifyOtp(request.getPhoneNumber(), request.getOtp());
        return ResponseEntity.ok(response);
    }
    
    /**
     * Signup with name and phone number
     * POST /api/v1/auth/signup
     * Returns 201 Created
     */
    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignupRequest request) {
        log.info("Signup request for phone: {}", request.getPhoneNumber());
        AuthResponse response = authService.signup(request.getName(), request.getPhoneNumber());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Create a new ADMIN user
     * POST /api/v1/auth/admin/create
     * Returns 201 Created
     */
    @PostMapping("/admin/create")
    public ResponseEntity<AuthResponse> createAdmin(@Valid @RequestBody CreateAdminRequest request) {
        log.info("Create admin request for phone: {} ({})", request.getPhoneNumber(), request.getEmail());
        AuthResponse response = authService.createAdmin(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Auth service is running");
    }
}
