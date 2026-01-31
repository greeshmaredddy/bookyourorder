package com.bookyourorder.bookyourorder.user.util;

import com.bookyourorder.bookyourorder.config.AppProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class RateLimiter {
    
    private final AppProperties appProperties;
    private final Map<String, RateLimitEntry> otpRequests = new HashMap<>();
    
    public RateLimiter(AppProperties appProperties) {
        this.appProperties = appProperties;
    }
    
    /**
     * Check if OTP request is allowed for phone number
     */
    public boolean isOtpRequestAllowed(String phoneNumber) {
        if (!appProperties.getRateLimit().getEnabled()) {
            return true;
        }
        
        RateLimitEntry entry = otpRequests.getOrDefault(phoneNumber, new RateLimitEntry());
        long now = System.currentTimeMillis();
        
        // Reset counter if more than 1 minute has passed
        if (now - entry.firstRequestTime > 60000) {
            entry.requestCount = 0;
            entry.firstRequestTime = now;
        }
        
        // Check if limit exceeded
        if (entry.requestCount >= appProperties.getRateLimit().getOtpRequestsPerMinute()) {
            log.warn("Rate limit exceeded for phone: {}. Requests: {}/{} per minute",
                    phoneNumber, entry.requestCount, appProperties.getRateLimit().getOtpRequestsPerMinute());
            return false;
        }
        
        // Increment counter
        entry.requestCount++;
        otpRequests.put(phoneNumber, entry);
        
        log.debug("OTP request allowed for phone: {}. Request count: {}/{}",
                phoneNumber, entry.requestCount, appProperties.getRateLimit().getOtpRequestsPerMinute());
        
        return true;
    }
    
    /**
     * Reset rate limit for phone number (after successful OTP verification)
     */
    public void resetRateLimit(String phoneNumber) {
        otpRequests.remove(phoneNumber);
        log.debug("Rate limit reset for phone: {}", phoneNumber);
    }
    
    private static class RateLimitEntry {
        int requestCount = 0;
        long firstRequestTime = System.currentTimeMillis();
    }
}
