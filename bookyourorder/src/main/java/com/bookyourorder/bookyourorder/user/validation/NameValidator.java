package com.bookyourorder.bookyourorder.user.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class NameValidator implements ConstraintValidator<ValidName, String> {
    
    @Override
    public void initialize(ValidName constraintAnnotation) {
    }
    
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            addConstraintViolation(context, "Name is required");
            return false;
        }
        
        // Trim whitespace
        String trimmed = value.trim();
        
        if (trimmed.isEmpty()) {
            addConstraintViolation(context, "Name is required");
            return false;
        }
        
        if (trimmed.length() < 3) {
            addConstraintViolation(context, "Name must be at least 3 characters");
            return false;
        }
        
        // Check if name contains only letters and spaces (after trimming leading/trailing)
        if (!trimmed.matches("^[a-zA-Z\\s]+$")) {
            addConstraintViolation(context, "Name can contain only letters and spaces");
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
