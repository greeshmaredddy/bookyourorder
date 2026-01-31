package com.bookyourorder.bookyourorder.user.util;

import com.bookyourorder.bookyourorder.config.AppProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RateLimiterTest {

    @Mock
    private AppProperties appProperties;

    @Mock
    private AppProperties.RateLimit rateLimitConfig;

    private RateLimiter rateLimiter;

    @BeforeEach
    public void setup() {
        when(appProperties.getRateLimit()).thenReturn(rateLimitConfig);
        when(rateLimitConfig.getOtpRequestsPerMinute()).thenReturn(3);
        when(rateLimitConfig.getEnabled()).thenReturn(true);
        // Create fresh RateLimiter for each test to ensure isolation
        rateLimiter = new RateLimiter(appProperties);
    }

    @Test
    public void testFirstRequest_AllowedForPhoneNumber() {
        String phoneNumber = "9876543210";
        assertTrue(rateLimiter.isOtpRequestAllowed(phoneNumber));
    }

    @Test
    public void testSecondRequest_AllowedForPhoneNumber() {
        String phoneNumber = "9876543210";
        rateLimiter.isOtpRequestAllowed(phoneNumber);
        assertTrue(rateLimiter.isOtpRequestAllowed(phoneNumber));
    }

    @Test
    public void testThirdRequest_AllowedForPhoneNumber() {
        String phoneNumber = "9876543210";
        rateLimiter.isOtpRequestAllowed(phoneNumber);
        rateLimiter.isOtpRequestAllowed(phoneNumber);
        assertTrue(rateLimiter.isOtpRequestAllowed(phoneNumber));
    }

    @Test
    public void testFourthRequest_DeniedForPhoneNumber() {
        String phoneNumber = "9876543210";
        rateLimiter.isOtpRequestAllowed(phoneNumber);
        rateLimiter.isOtpRequestAllowed(phoneNumber);
        rateLimiter.isOtpRequestAllowed(phoneNumber);
        assertFalse(rateLimiter.isOtpRequestAllowed(phoneNumber));
    }

    @Test
    public void testResetRateLimit() {
        String phoneNumber = "9876543210";
        rateLimiter.isOtpRequestAllowed(phoneNumber);
        rateLimiter.isOtpRequestAllowed(phoneNumber);
        rateLimiter.isOtpRequestAllowed(phoneNumber);
        
        assertFalse(rateLimiter.isOtpRequestAllowed(phoneNumber));
        
        rateLimiter.resetRateLimit(phoneNumber);
        
        assertTrue(rateLimiter.isOtpRequestAllowed(phoneNumber));
    }

    @Test
    public void testDifferentPhoneNumbers_Independent() {
        String phoneNumber1 = "9876543210";
        String phoneNumber2 = "9123456789";
        
        rateLimiter.isOtpRequestAllowed(phoneNumber1);
        rateLimiter.isOtpRequestAllowed(phoneNumber1);
        rateLimiter.isOtpRequestAllowed(phoneNumber1);
        
        assertTrue(rateLimiter.isOtpRequestAllowed(phoneNumber2));
        assertTrue(rateLimiter.isOtpRequestAllowed(phoneNumber2));
        assertTrue(rateLimiter.isOtpRequestAllowed(phoneNumber2));
        
        assertFalse(rateLimiter.isOtpRequestAllowed(phoneNumber1));
        assertFalse(rateLimiter.isOtpRequestAllowed(phoneNumber2));
    }

    @Test
    public void testConfigurableLimit() {
        when(rateLimitConfig.getOtpRequestsPerMinute()).thenReturn(2);
        RateLimiter newRateLimiter = new RateLimiter(appProperties);
        
        String phoneNumber = "9876543210";
        assertTrue(newRateLimiter.isOtpRequestAllowed(phoneNumber));
        assertTrue(newRateLimiter.isOtpRequestAllowed(phoneNumber));
        assertFalse(newRateLimiter.isOtpRequestAllowed(phoneNumber));
    }

    @Test
    public void testMultipleResets() {
        String phoneNumber = "9876543210";
        
        for (int i = 0; i < 3; i++) {
            rateLimiter.isOtpRequestAllowed(phoneNumber);
            rateLimiter.isOtpRequestAllowed(phoneNumber);
            rateLimiter.isOtpRequestAllowed(phoneNumber);
            
            assertFalse(rateLimiter.isOtpRequestAllowed(phoneNumber));
            
            rateLimiter.resetRateLimit(phoneNumber);
            
            assertTrue(rateLimiter.isOtpRequestAllowed(phoneNumber));
        }
    }
}
