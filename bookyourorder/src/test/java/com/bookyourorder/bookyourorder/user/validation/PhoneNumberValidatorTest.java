package com.bookyourorder.bookyourorder.user.validation;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PhoneNumberValidatorTest {

    @Mock
    private ConstraintValidatorContext context;

    private PhoneNumberValidator validator;

    @BeforeEach
    public void setup() {
        validator = new PhoneNumberValidator();
        // Mock constraint context builder with lenient stubbings
        ConstraintValidatorContext.ConstraintViolationBuilder builder = mock(ConstraintValidatorContext.ConstraintViolationBuilder.class);
        lenient().when(context.buildConstraintViolationWithTemplate(anyString())).thenReturn(builder);
        lenient().when(builder.addConstraintViolation()).thenReturn(context);
    }

    @Test
    public void testValidPhoneNumber() {
        assertTrue(validator.isValid("9876543210", context));
    }

    @Test
    public void testValidPhoneNumber_StartsWithSix() {
        assertTrue(validator.isValid("6123456789", context));
    }

    @Test
    public void testValidPhoneNumber_StartsWithSeven() {
        assertTrue(validator.isValid("7123456789", context));
    }

    @Test
    public void testValidPhoneNumber_StartsWithEight() {
        assertTrue(validator.isValid("8123456789", context));
    }

    @Test
    public void testValidPhoneNumber_StartsWithNine() {
        assertTrue(validator.isValid("9123456789", context));
    }

    @Test
    public void testInvalidPhoneNumber_StartsWithZero() {
        assertFalse(validator.isValid("0123456789", context));
    }

    @Test
    public void testInvalidPhoneNumber_StartsWithOne() {
        assertFalse(validator.isValid("1123456789", context));
    }

    @Test
    public void testInvalidPhoneNumber_TooShort() {
        assertFalse(validator.isValid("912345678", context));
    }

    @Test
    public void testInvalidPhoneNumber_TooLong() {
        assertFalse(validator.isValid("98765432101", context));
    }

    @Test
    public void testInvalidPhoneNumber_WithLetters() {
        assertFalse(validator.isValid("987654321a", context));
    }

    @Test
    public void testInvalidPhoneNumber_WithSpecialCharacters() {
        assertFalse(validator.isValid("987-654-3210", context));
    }

    @Test
    public void testInvalidPhoneNumber_Empty() {
        assertFalse(validator.isValid("", context));
    }

    @Test
    public void testInvalidPhoneNumber_Null() {
        assertFalse(validator.isValid(null, context));
    }

    @Test
    public void testInvalidPhoneNumber_WithSpaces() {
        assertFalse(validator.isValid("9876 543 210", context));
    }
}
