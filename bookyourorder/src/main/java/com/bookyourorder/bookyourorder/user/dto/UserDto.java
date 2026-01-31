package com.bookyourorder.bookyourorder.user.dto;

import com.bookyourorder.bookyourorder.user.entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private Long id;
    private String phoneNumber;
    private String name;
    private String email;
    private UserRole role;
}
