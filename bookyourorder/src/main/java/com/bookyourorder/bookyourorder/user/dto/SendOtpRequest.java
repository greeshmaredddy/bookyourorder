package com.bookyourorder.bookyourorder.user.dto;

import com.bookyourorder.bookyourorder.user.validation.ValidPhoneNumber;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SendOtpRequest {
    
    @ValidPhoneNumber(message = "Invalid phone number format")
    private String phoneNumber;
}
