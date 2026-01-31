package com.bookyourorder.bookyourorder.user.dto;

import com.bookyourorder.bookyourorder.user.validation.ValidPhoneNumber;
import com.bookyourorder.bookyourorder.user.validation.ValidName;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating admin user
 * Only SUPER_ADMIN can create admins
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateAdminRequest {
    
    @ValidName
    private String name;
    
    @ValidPhoneNumber
    private String phoneNumber;
    
    @NotBlank(message = "Email is required for admin")
    private String email;
}
