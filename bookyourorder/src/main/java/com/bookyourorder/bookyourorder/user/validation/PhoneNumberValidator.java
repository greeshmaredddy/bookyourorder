package com.bookyourorder.bookyourorder.user.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PhoneNumberValidator implements ConstraintValidator<ValidPhoneNumber, String> {
    
    @Override
    public void initialize(ValidPhoneNumber constraintAnnotation) {
    }
    
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            addConstraintViolation(context, "Phone number is required");
            return false;
        }
        
        if (value.isEmpty()) {
            addConstraintViolation(context, "Phone number is required");
            return false;
        }
        
        if (!value.matches("\\d+")) {
            addConstraintViolation(context, "Phone number must contain only digits");
            return false;
        }
        
        if (value.length() != 10) {
            addConstraintViolation(context, "Phone number must be exactly 10 digits");
            return false;
        }
        
        if (!value.matches("^[6-9]\\d{9}$")) {
            addConstraintViolation(context, "Phone number must start with 6, 7, 8, or 9");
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
