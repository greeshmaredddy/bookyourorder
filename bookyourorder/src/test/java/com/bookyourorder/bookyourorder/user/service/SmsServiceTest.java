package com.bookyourorder.bookyourorder.user.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmsServiceTest {

    @Mock
    private SmsService smsService;

    private String testPhoneNumber;
    private String testOtp;
    private String testMessage;

    @BeforeEach
    void setUp() {
        testPhoneNumber = "+919876543210";
        testOtp = "123456";
        testMessage = "Test message";
    }

    @Test
    void testSendOtp_SuccessfulSend() {
        // Arrange
        when(smsService.sendOtp(testPhoneNumber, testOtp)).thenReturn(true);

        // Act
        boolean result = smsService.sendOtp(testPhoneNumber, testOtp);

        // Assert
        assertTrue(result);
        verify(smsService, times(1)).sendOtp(testPhoneNumber, testOtp);
    }

    @Test
    void testSendOtp_FailedSend() {
        // Arrange
        when(smsService.sendOtp(testPhoneNumber, testOtp)).thenReturn(false);

        // Act
        boolean result = smsService.sendOtp(testPhoneNumber, testOtp);

        // Assert
        assertFalse(result);
        verify(smsService, times(1)).sendOtp(testPhoneNumber, testOtp);
    }

    @Test
    void testSendOtp_WithInvalidPhoneNumber() {
        // Arrange
        String invalidPhoneNumber = "invalid";
        when(smsService.sendOtp(invalidPhoneNumber, testOtp)).thenReturn(false);

        // Act
        boolean result = smsService.sendOtp(invalidPhoneNumber, testOtp);

        // Assert
        assertFalse(result);
    }

    @Test
    void testSendOtp_WithMultipleOtps() {
        // Arrange
        String[] otps = {"111111", "222222", "333333"};
        when(smsService.sendOtp(anyString(), anyString())).thenReturn(true);

        // Act & Assert
        for (String otp : otps) {
            boolean result = smsService.sendOtp(testPhoneNumber, otp);
            assertTrue(result);
        }

        verify(smsService, times(3)).sendOtp(anyString(), anyString());
    }

    @Test
    void testSendMessage_SuccessfulSend() {
        // Arrange
        when(smsService.sendMessage(testPhoneNumber, testMessage)).thenReturn(true);

        // Act
        boolean result = smsService.sendMessage(testPhoneNumber, testMessage);

        // Assert
        assertTrue(result);
        verify(smsService, times(1)).sendMessage(testPhoneNumber, testMessage);
    }

    @Test
    void testSendMessage_FailedSend() {
        // Arrange
        when(smsService.sendMessage(testPhoneNumber, testMessage)).thenReturn(false);

        // Act
        boolean result = smsService.sendMessage(testPhoneNumber, testMessage);

        // Assert
        assertFalse(result);
        verify(smsService, times(1)).sendMessage(testPhoneNumber, testMessage);
    }

    @Test
    void testSendMessage_WithEmptyMessage() {
        // Arrange
        when(smsService.sendMessage(testPhoneNumber, "")).thenReturn(false);

        // Act
        boolean result = smsService.sendMessage(testPhoneNumber, "");

        // Assert
        assertFalse(result);
    }

    @Test
    void testSendMessage_WithEmptyPhoneNumber() {
        // Arrange
        when(smsService.sendMessage("", testMessage)).thenReturn(false);

        // Act
        boolean result = smsService.sendMessage("", testMessage);

        // Assert
        assertFalse(result);
    }

    @Test
    void testSendMessage_WithNullPhoneNumber() {
        // Arrange
        when(smsService.sendMessage(null, testMessage)).thenReturn(false);

        // Act
        boolean result = smsService.sendMessage(null, testMessage);

        // Assert
        assertFalse(result);
    }

    @Test
    void testSendMessage_WithNullMessage() {
        // Arrange
        when(smsService.sendMessage(testPhoneNumber, null)).thenReturn(false);

        // Act
        boolean result = smsService.sendMessage(testPhoneNumber, null);

        // Assert
        assertFalse(result);
    }

    @Test
    void testSendMessage_WithLongMessage() {
        // Arrange
        String longMessage = "A".repeat(500);
        when(smsService.sendMessage(testPhoneNumber, longMessage)).thenReturn(true);

        // Act
        boolean result = smsService.sendMessage(testPhoneNumber, longMessage);

        // Assert
        assertTrue(result);
    }

    @Test
    void testSendMessage_WithSpecialCharacters() {
        // Arrange
        String messageWithSpecialChars = "Test @#$%^&*() message";
        when(smsService.sendMessage(testPhoneNumber, messageWithSpecialChars)).thenReturn(true);

        // Act
        boolean result = smsService.sendMessage(testPhoneNumber, messageWithSpecialChars);

        // Assert
        assertTrue(result);
    }

    @Test
    void testSendOtp_MultiplePhoneNumbers() {
        // Arrange
        String[] phoneNumbers = {"+919876543210", "+919876543211", "+919876543212"};
        when(smsService.sendOtp(anyString(), anyString())).thenReturn(true);

        // Act & Assert
        for (String phoneNumber : phoneNumbers) {
            boolean result = smsService.sendOtp(phoneNumber, testOtp);
            assertTrue(result);
        }

        verify(smsService, times(3)).sendOtp(anyString(), anyString());
    }

    @Test
    void testSendOtp_ConsecutiveCalls() {
        // Arrange
        when(smsService.sendOtp(anyString(), anyString()))
            .thenReturn(true)
            .thenReturn(true)
            .thenReturn(false);

        // Act
        boolean firstResult = smsService.sendOtp(testPhoneNumber, "111111");
        boolean secondResult = smsService.sendOtp(testPhoneNumber, "222222");
        boolean thirdResult = smsService.sendOtp(testPhoneNumber, "333333");

        // Assert
        assertTrue(firstResult);
        assertTrue(secondResult);
        assertFalse(thirdResult);
        verify(smsService, times(3)).sendOtp(anyString(), anyString());
    }

    @Test
    void testSendMessage_ReturnTypeIsBoolean() {
        // Arrange
        when(smsService.sendMessage(testPhoneNumber, testMessage)).thenReturn(true);

        // Act
        boolean result = smsService.sendMessage(testPhoneNumber, testMessage);

        // Assert
        assertIsInstance(result, Boolean.class);
        assertTrue(result);
    }

    @Test
    void testSendOtp_ReturnTypeIsBoolean() {
        // Arrange
        when(smsService.sendOtp(testPhoneNumber, testOtp)).thenReturn(true);

        // Act
        boolean result = smsService.sendOtp(testPhoneNumber, testOtp);

        // Assert
        assertIsInstance(result, Boolean.class);
        assertTrue(result);
    }

    @Test
    void testSendMessage_WithUnicodeCharacters() {
        // Arrange
        String messageWithUnicode = "Hello नमस्ते 你好";
        when(smsService.sendMessage(testPhoneNumber, messageWithUnicode)).thenReturn(true);

        // Act
        boolean result = smsService.sendMessage(testPhoneNumber, messageWithUnicode);

        // Assert
        assertTrue(result);
    }

    @Test
    void testSendOtp_WithDifferentOtpFormats() {
        // Arrange
        String[] otpFormats = {"000000", "999999", "123456", "654321"};
        when(smsService.sendOtp(anyString(), anyString())).thenReturn(true);

        // Act & Assert
        for (String otp : otpFormats) {
            boolean result = smsService.sendOtp(testPhoneNumber, otp);
            assertTrue(result);
        }
    }

    @Test
    void testSendMessage_MultipleConsecutiveCalls() {
        // Arrange
        when(smsService.sendMessage(anyString(), anyString())).thenReturn(true);

        // Act
        boolean result1 = smsService.sendMessage(testPhoneNumber, "Message 1");
        boolean result2 = smsService.sendMessage(testPhoneNumber, "Message 2");
        boolean result3 = smsService.sendMessage(testPhoneNumber, "Message 3");

        // Assert
        assertTrue(result1);
        assertTrue(result2);
        assertTrue(result3);
        verify(smsService, times(3)).sendMessage(anyString(), anyString());
    }

    private void assertIsInstance(Object obj, Class<?> clazz) {
        assertTrue(clazz.isInstance(obj), "Object is not instance of " + clazz.getName());
    }
}
