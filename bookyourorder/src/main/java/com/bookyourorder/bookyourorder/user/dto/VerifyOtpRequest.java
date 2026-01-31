package com.bookyourorder.bookyourorder.user.dto;

import com.bookyourorder.bookyourorder.user.validation.ValidPhoneNumber;
import com.bookyourorder.bookyourorder.user.validation.ValidOtp;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerifyOtpRequest {
    
    @ValidPhoneNumber(message = "Invalid phone number format")
    private String phoneNumber;
    
    @ValidOtp(message = "Invalid OTP format")
    private String otp;
}
