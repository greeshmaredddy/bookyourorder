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
public class OtpValidatorTest {

    @Mock
    private ConstraintValidatorContext context;

    private OtpValidator validator;

    @BeforeEach
    public void setup() {
        validator = new OtpValidator();
        // Mock constraint context builder with lenient stubbings
        ConstraintValidatorContext.ConstraintViolationBuilder builder = mock(ConstraintValidatorContext.ConstraintViolationBuilder.class);
        lenient().when(context.buildConstraintViolationWithTemplate(anyString())).thenReturn(builder);
        lenient().when(builder.addConstraintViolation()).thenReturn(context);
    }

    @Test
    public void testValidOtp() {
        assertTrue(validator.isValid("1234", context));
    }

    @Test
    public void testValidOtp_Zeros() {
        assertTrue(validator.isValid("0000", context));
    }

    @Test
    public void testValidOtp_Nines() {
        assertTrue(validator.isValid("9999", context));
    }

    @Test
    public void testValidOtp_Mixed() {
        assertTrue(validator.isValid("5678", context));
    }

    @Test
    public void testInvalidOtp_TooShort() {
        assertFalse(validator.isValid("123", context));
    }

    @Test
    public void testInvalidOtp_TooLong() {
        assertFalse(validator.isValid("12345", context));
    }

    @Test
    public void testInvalidOtp_WithLetters() {
        assertFalse(validator.isValid("123a", context));
    }

    @Test
    public void testInvalidOtp_WithSpecialCharacters() {
        assertFalse(validator.isValid("12-34", context));
    }

    @Test
    public void testInvalidOtp_Empty() {
        assertFalse(validator.isValid("", context));
    }

    @Test
    public void testInvalidOtp_WithSpaces() {
        assertFalse(validator.isValid("12 34", context));
    }

    @Test
    public void testValidOtp_Null() {
        assertFalse(validator.isValid(null, context));
    }
}
