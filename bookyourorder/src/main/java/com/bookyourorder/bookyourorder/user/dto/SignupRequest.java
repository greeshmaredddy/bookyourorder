package com.bookyourorder.bookyourorder.user.dto;

import com.bookyourorder.bookyourorder.user.validation.ValidName;
import com.bookyourorder.bookyourorder.user.validation.ValidPhoneNumber;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignupRequest {
    
    @ValidName(message = "Invalid name format")
    private String name;
    
    @ValidPhoneNumber(message = "Invalid phone number format")
    private String phoneNumber;
}
