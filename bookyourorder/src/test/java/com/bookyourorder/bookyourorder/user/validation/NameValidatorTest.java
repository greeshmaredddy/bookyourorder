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
public class NameValidatorTest {

    @Mock
    private ConstraintValidatorContext context;

    private NameValidator validator;

    @BeforeEach
    public void setup() {
        validator = new NameValidator();
        // Mock constraint context builder with lenient stubbings
        ConstraintValidatorContext.ConstraintViolationBuilder builder = mock(ConstraintValidatorContext.ConstraintViolationBuilder.class);
        lenient().when(context.buildConstraintViolationWithTemplate(anyString())).thenReturn(builder);
        lenient().when(builder.addConstraintViolation()).thenReturn(context);
    }

    @Test
    public void testValidName() {
        assertTrue(validator.isValid("John Doe", context));
    }

    @Test
    public void testValidName_OnlyLetters() {
        assertTrue(validator.isValid("Alice", context));
    }

    @Test
    public void testValidName_WithSpace() {
        assertTrue(validator.isValid("Mary Jane", context));
    }

    @Test
    public void testValidName_LongName() {
        assertTrue(validator.isValid("Alexander Christoph Everett", context));
    }

    @Test
    public void testValidName_MinLength() {
        assertTrue(validator.isValid("Bob", context));
    }

    @Test
    public void testInvalidName_TooShort() {
        assertFalse(validator.isValid("Jo", context));
    }

    @Test
    public void testInvalidName_WithNumbers() {
        assertFalse(validator.isValid("John123", context));
    }

    @Test
    public void testInvalidName_WithSpecialCharacters() {
        assertFalse(validator.isValid("John@Doe", context));
    }

    @Test
    public void testInvalidName_Empty() {
        assertFalse(validator.isValid("", context));
    }

    @Test
    public void testInvalidName_OnlySpaces() {
        assertFalse(validator.isValid("   ", context));
    }

    @Test
    public void testInvalidName_WithDash() {
        assertFalse(validator.isValid("John-Doe", context));
    }

    @Test
    public void testValidName_Null() {
        assertFalse(validator.isValid(null, context));
    }

    @Test
    public void testInvalidName_SingleLetter() {
        assertFalse(validator.isValid("A", context));
    }

    @Test
    public void testValidName_MultipleSpaces() {
        assertTrue(validator.isValid("Mary Jane Smith", context));
    }
}
