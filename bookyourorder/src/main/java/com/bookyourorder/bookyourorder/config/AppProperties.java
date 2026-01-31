package com.bookyourorder.bookyourorder.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
@Data
public class AppProperties {
    
    private Otp otp = new Otp();
    private Jwt jwt = new Jwt();
    private RateLimit rateLimit = new RateLimit();
    private Api api = new Api();
    
    @Data
    public static class Otp {
        private Integer maxAttempts = 5;
        private Integer expiryMinutes = 10;
        private Integer length = 4;
    }
    
    @Data
    public static class Jwt {
        private String secret = "default_secret_key_change_in_production";
        private Integer expiryHours = 24;
        private Integer refreshExpiryHours = 168;
    }
    
    @Data
    public static class RateLimit {
        private Integer otpRequestsPerMinute = 100;
        private Boolean enabled = true;
    }
    
    @Data
    public static class Api {
        private String version = "/v1";
    }
}
