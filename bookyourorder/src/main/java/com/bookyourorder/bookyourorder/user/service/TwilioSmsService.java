package com.bookyourorder.bookyourorder.user.service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Implementation of SmsService using Twilio API
 */
@Service
@Slf4j
public class TwilioSmsService implements SmsService {
    
    @Value("${twilio.account-sid:}")
    private String accountSid;
    
    @Value("${twilio.auth-token:}")
    private String authToken;
    
    @Value("${twilio.from-number:}")
    private String fromNumber;
    
    @Value("${sms.enabled:false}")
    private boolean smsEnabled;
    
    @Override
    public boolean sendOtp(String phoneNumber, String otp) {
        String message = "Your BookYourOrder OTP is: " + otp + ". Valid for 10 minutes.";
        return sendMessage(phoneNumber, message);
    }
    
    @Override
    public boolean sendMessage(String phoneNumber, String message) {
        // If SMS is disabled, just log the message for testing
        if (!smsEnabled) {
            log.info("SMS is disabled. Test mode - Message to {}: {}", phoneNumber, message);
            return true;
        }
        
        // Check if Twilio credentials are configured
        if (accountSid == null || accountSid.isEmpty() || 
            authToken == null || authToken.isEmpty() || 
            fromNumber == null || fromNumber.isEmpty()) {
            log.warn("Twilio credentials not configured. Cannot send SMS.");
            log.info("Test mode - Message to {}: {}", phoneNumber, message);
            return false;
        }
        
        try {
            // Initialize Twilio with credentials
            Twilio.init(accountSid, authToken);
            
            // Send SMS using Twilio
            Message msg = Message.creator(
                    new PhoneNumber(phoneNumber),    // To number
                    new PhoneNumber(fromNumber),     // From number
                    message)                          // Message body
                .create();
            
            log.info("SMS sent successfully. SID: {}", msg.getSid());
            return true;
            
        } catch (Exception e) {
            log.error("Failed to send SMS to {}: {}", phoneNumber, e.getMessage());
            return false;
        }
    }
}
