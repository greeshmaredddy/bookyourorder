package com.bookyourorder.bookyourorder.user.service;

/**
 * Interface for sending SMS messages
 */
public interface SmsService {
    /**
     * Send OTP via SMS to the given phone number
     * @param phoneNumber the phone number to send OTP to
     * @param otp the OTP code to send
     * @return true if SMS was sent successfully, false otherwise
     */
    boolean sendOtp(String phoneNumber, String otp);
    
    /**
     * Send a generic SMS message
     * @param phoneNumber the phone number to send message to
     * @param message the message content
     * @return true if SMS was sent successfully, false otherwise
     */
    boolean sendMessage(String phoneNumber, String message);
}
