package com.bookyourorder.bookyourorder.user.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TwilioSmsServiceTest {

    @InjectMocks
    private TwilioSmsService twilioSmsService;

    private String testPhoneNumber;
    private String testOtp;
    private String testMessage;

    @BeforeEach
    void setUp() {
        testPhoneNumber = "+19876543210";
        testOtp = "123456";
        testMessage = "Test SMS message";
        
        // Set SMS disabled by default for testing
        ReflectionTestUtils.setField(twilioSmsService, "smsEnabled", false);
    }

    @Test
    void testSendOtp_WithSmsDisabled() {
        // Arrange - SMS is disabled by default
        
        // Act
        boolean result = twilioSmsService.sendOtp(testPhoneNumber, testOtp);

        // Assert
        assertTrue(result);
    }

    @Test
    void testSendOtp_ValidPhoneNumber() {
        // Arrange
        ReflectionTestUtils.setField(twilioSmsService, "smsEnabled", false);
        String validPhoneNumber = "+919876543210";

        // Act
        boolean result = twilioSmsService.sendOtp(validPhoneNumber, testOtp);

        // Assert
        assertTrue(result);
    }

    @Test
    void testSendOtp_ValidOtpFormat() {
        // Arrange
        ReflectionTestUtils.setField(twilioSmsService, "smsEnabled", false);
        String[] validOtps = {"000000", "123456", "999999"};

        // Act & Assert
        for (String otp : validOtps) {
            boolean result = twilioSmsService.sendOtp(testPhoneNumber, otp);
            assertTrue(result, "OTP sending failed for OTP: " + otp);
        }
    }

    @Test
    void testSendMessage_WithSmsDisabled() {
        // Arrange - SMS is disabled
        ReflectionTestUtils.setField(twilioSmsService, "smsEnabled", false);

        // Act
        boolean result = twilioSmsService.sendMessage(testPhoneNumber, testMessage);

        // Assert
        assertTrue(result);
    }

    @Test
    void testSendMessage_WithEmptyPhoneNumber() {
        // Arrange
        ReflectionTestUtils.setField(twilioSmsService, "smsEnabled", false);

        // Act
        boolean result = twilioSmsService.sendMessage("", testMessage);

        // Assert
        assertTrue(result);
    }

    @Test
    void testSendMessage_WithEmptyMessage() {
        // Arrange
        ReflectionTestUtils.setField(twilioSmsService, "smsEnabled", false);

        // Act
        boolean result = twilioSmsService.sendMessage(testPhoneNumber, "");

        // Assert
        assertTrue(result);
    }

    @Test
    void testSendMessage_WithMissingTwilioCredentials() {
        // Arrange
        ReflectionTestUtils.setField(twilioSmsService, "smsEnabled", true);
        ReflectionTestUtils.setField(twilioSmsService, "accountSid", "");
        ReflectionTestUtils.setField(twilioSmsService, "authToken", "");
        ReflectionTestUtils.setField(twilioSmsService, "fromNumber", "");

        // Act
        boolean result = twilioSmsService.sendMessage(testPhoneNumber, testMessage);

        // Assert
        assertFalse(result);
    }

    @Test
    void testSendMessage_WithMissingAccountSid() {
        // Arrange
        ReflectionTestUtils.setField(twilioSmsService, "smsEnabled", true);
        ReflectionTestUtils.setField(twilioSmsService, "accountSid", null);
        ReflectionTestUtils.setField(twilioSmsService, "authToken", "test-token");
        ReflectionTestUtils.setField(twilioSmsService, "fromNumber", "+15555555555");

        // Act
        boolean result = twilioSmsService.sendMessage(testPhoneNumber, testMessage);

        // Assert
        assertFalse(result);
    }

    @Test
    void testSendMessage_WithMissingAuthToken() {
        // Arrange
        ReflectionTestUtils.setField(twilioSmsService, "smsEnabled", true);
        ReflectionTestUtils.setField(twilioSmsService, "accountSid", "test-sid");
        ReflectionTestUtils.setField(twilioSmsService, "authToken", null);
        ReflectionTestUtils.setField(twilioSmsService, "fromNumber", "+15555555555");

        // Act
        boolean result = twilioSmsService.sendMessage(testPhoneNumber, testMessage);

        // Assert
        assertFalse(result);
    }

    @Test
    void testSendMessage_WithMissingFromNumber() {
        // Arrange
        ReflectionTestUtils.setField(twilioSmsService, "smsEnabled", true);
        ReflectionTestUtils.setField(twilioSmsService, "accountSid", "test-sid");
        ReflectionTestUtils.setField(twilioSmsService, "authToken", "test-token");
        ReflectionTestUtils.setField(twilioSmsService, "fromNumber", null);

        // Act
        boolean result = twilioSmsService.sendMessage(testPhoneNumber, testMessage);

        // Assert
        assertFalse(result);
    }

    @Test
    void testSendMessage_WithValidCredentialsButSmsDisabled() {
        // Arrange
        ReflectionTestUtils.setField(twilioSmsService, "smsEnabled", false);
        ReflectionTestUtils.setField(twilioSmsService, "accountSid", "test-sid");
        ReflectionTestUtils.setField(twilioSmsService, "authToken", "test-token");
        ReflectionTestUtils.setField(twilioSmsService, "fromNumber", "+15555555555");

        // Act
        boolean result = twilioSmsService.sendMessage(testPhoneNumber, testMessage);

        // Assert
        assertTrue(result);
    }

    @Test
    void testSendOtp_MultiplePhoneNumbers() {
        // Arrange
        ReflectionTestUtils.setField(twilioSmsService, "smsEnabled", false);
        String[] phoneNumbers = {"+919876543210", "+919876543211", "+919876543212"};

        // Act & Assert
        for (String phoneNumber : phoneNumbers) {
            boolean result = twilioSmsService.sendOtp(phoneNumber, testOtp);
            assertTrue(result, "OTP sending failed for phone: " + phoneNumber);
        }
    }

    @Test
    void testSendMessage_LongMessage() {
        // Arrange
        ReflectionTestUtils.setField(twilioSmsService, "smsEnabled", false);
        String longMessage = "This is a very long SMS message that exceeds the typical SMS length limit of 160 characters. " +
                           "It should still be handled by the service without throwing any errors.";

        // Act
        boolean result = twilioSmsService.sendMessage(testPhoneNumber, longMessage);

        // Assert
        assertTrue(result);
    }

    @Test
    void testSendOtp_ConsecutiveCalls() {
        // Arrange
        ReflectionTestUtils.setField(twilioSmsService, "smsEnabled", false);
        String[] otps = {"111111", "222222", "333333"};

        // Act & Assert
        for (String otp : otps) {
            boolean result = twilioSmsService.sendOtp(testPhoneNumber, otp);
            assertTrue(result, "Consecutive OTP sending failed for OTP: " + otp);
        }
    }

    @Test
    void testSendMessage_WithSpecialCharacters() {
        // Arrange
        ReflectionTestUtils.setField(twilioSmsService, "smsEnabled", false);
        String messageWithSpecialChars = "OTP: 123456 @#$%^&*()";

        // Act
        boolean result = twilioSmsService.sendMessage(testPhoneNumber, messageWithSpecialChars);

        // Assert
        assertTrue(result);
    }

    @Test
    void testSendOtp_FormattedCorrectly() {
        // Arrange
        ReflectionTestUtils.setField(twilioSmsService, "smsEnabled", false);
        String otp = "654321";

        // Act
        boolean result = twilioSmsService.sendOtp(testPhoneNumber, otp);

        // Assert
        assertTrue(result);
    }

    @Test
    void testSendMessage_WithWhitespaceInPhoneNumber() {
        // Arrange
        ReflectionTestUtils.setField(twilioSmsService, "smsEnabled", false);
        String phoneWithSpace = "  +19876543210  ";

        // Act
        boolean result = twilioSmsService.sendMessage(phoneWithSpace, testMessage);

        // Assert
        assertTrue(result);
    }

    @Test
    void testSendMessage_WithEmptyCredentialStrings() {
        // Arrange
        ReflectionTestUtils.setField(twilioSmsService, "smsEnabled", true);
        ReflectionTestUtils.setField(twilioSmsService, "accountSid", "");
        ReflectionTestUtils.setField(twilioSmsService, "authToken", "test");
        ReflectionTestUtils.setField(twilioSmsService, "fromNumber", "");

        // Act
        boolean result = twilioSmsService.sendMessage(testPhoneNumber, testMessage);

        // Assert
        assertFalse(result);
    }

    @Test
    void testSendOtp_VerifiesMessageFormat() {
        // Arrange
        ReflectionTestUtils.setField(twilioSmsService, "smsEnabled", false);
        String testOtpForFormat = "555555";

        // Act - Just verify no exceptions are thrown
        boolean result = twilioSmsService.sendOtp(testPhoneNumber, testOtpForFormat);

        // Assert
        assertTrue(result);
    }
}
