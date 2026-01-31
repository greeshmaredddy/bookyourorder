package com.bookyourorder.bookyourorder.user.dto;

import com.bookyourorder.bookyourorder.user.validation.ValidPhoneNumber;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PromoteAdminRequest {
    
    @ValidPhoneNumber
    private String phoneNumber;
}
