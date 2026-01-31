package com.bookyourorder.bookyourorder.user.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class OtpValidator implements ConstraintValidator<ValidOtp, String> {
    
    @Override
    public void initialize(ValidOtp constraintAnnotation) {
    }
    
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            addConstraintViolation(context, "OTP is required");
            return false;
        }
        
        if (value.isEmpty()) {
            addConstraintViolation(context, "OTP is required");
            return false;
        }
        
        if (!value.matches("\\d+")) {
            addConstraintViolation(context, "OTP must contain only digits");
            return false;
        }
        
        if (value.length() != 4) {
            addConstraintViolation(context, "OTP must be exactly 4 digits");
            return false;
        }
        
        return true;
    }
    
    private void addConstraintViolation(ConstraintValidatorContext context, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message)
               .addConstraintViolation();
    }
}
