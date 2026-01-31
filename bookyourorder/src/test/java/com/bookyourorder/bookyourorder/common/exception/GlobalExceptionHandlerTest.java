package com.bookyourorder.bookyourorder.common.exception;

import com.bookyourorder.bookyourorder.user.exception.InvalidOtpException;
import com.bookyourorder.bookyourorder.user.exception.OtpExpiredException;
import com.bookyourorder.bookyourorder.user.exception.OtpSendException;
import com.bookyourorder.bookyourorder.user.exception.RateLimitExceededException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for GlobalExceptionHandler.
 * Tests each exception handler method independently.
 */
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    // ============ AUTHENTICATION & AUTHORIZATION TESTS ============

    @Test
    @DisplayName("handleAuthenticationException returns 401 with proper JSON structure")
    void handleAuthenticationException_returnsCorrectResponse() {
        BadCredentialsException ex = new BadCredentialsException("Invalid credentials");
        
        Map<String, Object> response = handler.handleAuthenticationException(ex);
        
        assertEquals(false, response.get("success"));
        assertEquals("Unauthorized - Authentication required", response.get("message"));
        assertEquals("Invalid credentials", response.get("error"));
        assertEquals(HttpStatus.UNAUTHORIZED.value(), response.get("status"));
        assertNotNull(response.get("timestamp"));
    }

    @Test
    @DisplayName("handleAuthenticationException handles null message")
    void handleAuthenticationException_handlesNullMessage() {
        BadCredentialsException ex = new BadCredentialsException(null);
        
        Map<String, Object> response = handler.handleAuthenticationException(ex);
        
        assertEquals(false, response.get("success"));
        assertEquals(401, response.get("status"));
        assertEquals("Missing or invalid JWT token", response.get("error"));
    }

    @Test
    @DisplayName("handleAccessDeniedException returns 403 with proper JSON structure")
    void handleAccessDeniedException_returnsCorrectResponse() {
        AccessDeniedException ex = new AccessDeniedException("Access is denied");
        
        Map<String, Object> response = handler.handleAccessDeniedException(ex);
        
        assertEquals(false, response.get("success"));
        assertEquals("Access denied - insufficient permissions", response.get("message"));
        assertEquals("Access is denied", response.get("error"));
        assertEquals(HttpStatus.FORBIDDEN.value(), response.get("status"));
        assertNotNull(response.get("timestamp"));
    }

    // ============ OTP EXCEPTION TESTS ============

    @Test
    @DisplayName("handleInvalidOtpException returns 400 with proper message")
    void handleInvalidOtpException_returnsCorrectResponse() {
        InvalidOtpException ex = new InvalidOtpException("Invalid OTP provided. 2 attempts remaining.");
        
        Map<String, Object> response = handler.handleInvalidOtpException(ex);
        
        assertEquals(false, response.get("success"));
        assertEquals("OTP verification failed", response.get("message"));
        assertEquals("Invalid OTP provided. 2 attempts remaining.", response.get("error"));
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.get("status"));
    }

    @Test
    @DisplayName("handleOtpExpiredException returns 400 with proper message")
    void handleOtpExpiredException_returnsCorrectResponse() {
        OtpExpiredException ex = new OtpExpiredException("OTP has expired. Please request a new OTP.");
        
        Map<String, Object> response = handler.handleOtpExpiredException(ex);
        
        assertEquals(false, response.get("success"));
        assertEquals("OTP has expired", response.get("message"));
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.get("status"));
    }

    @Test
    @DisplayName("handleOtpSendException returns 503 Service Unavailable")
    void handleOtpSendException_returns503Response() {
        OtpSendException ex = new OtpSendException("Failed to send OTP. Please try again.");
        
        Map<String, Object> response = handler.handleOtpSendException(ex);
        
        assertEquals(false, response.get("success"));
        assertEquals("SMS service unavailable", response.get("message"));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE.value(), response.get("status"));
    }

    @Test
    @DisplayName("handleRateLimitExceededException returns 429 Too Many Requests")
    void handleRateLimitExceededException_returns429Response() {
        RateLimitExceededException ex = new RateLimitExceededException("Too many OTP requests. Please try again later.");
        
        Map<String, Object> response = handler.handleRateLimitExceededException(ex);
        
        assertEquals(false, response.get("success"));
        assertEquals("Too many requests", response.get("message"));
        assertEquals(HttpStatus.TOO_MANY_REQUESTS.value(), response.get("status"));
    }

    // ============ RESOURCE & BUSINESS EXCEPTION TESTS ============

    @Test
    @DisplayName("handleResourceNotFoundException returns 404 with resource details")
    void handleResourceNotFoundException_returnsCorrectResponse() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Restaurant", "id", 123L);
        
        Map<String, Object> response = handler.handleResourceNotFoundException(ex);
        
        assertEquals(false, response.get("success"));
        assertEquals("Resource not found", response.get("message"));
        assertEquals("Restaurant not found with id: '123'", response.get("error"));
        assertEquals(HttpStatus.NOT_FOUND.value(), response.get("status"));
    }

    @Test
    @DisplayName("handleBusinessException returns 400 with error code")
    void handleBusinessException_returnsCorrectResponseWithErrorCode() {
        BusinessException ex = new BusinessException("Failed to create restaurant", "RESTAURANT_CREATE_FAILED");
        
        Map<String, Object> response = handler.handleBusinessException(ex);
        
        assertEquals(false, response.get("success"));
        assertEquals("Business rule violation", response.get("message"));
        assertEquals("RESTAURANT_CREATE_FAILED", response.get("errorCode"));
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.get("status"));
    }

    @Test
    @DisplayName("handleIllegalArgumentException returns 400 for invalid arguments")
    void handleIllegalArgumentException_returnsCorrectResponse() {
        IllegalArgumentException ex = new IllegalArgumentException("File size exceeds maximum: 10MB");
        
        Map<String, Object> response = handler.handleIllegalArgumentException(ex);
        
        assertEquals(false, response.get("success"));
        assertEquals("Invalid request parameter", response.get("message"));
        assertEquals("File size exceeds maximum: 10MB", response.get("error"));
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.get("status"));
    }

    // ============ VALIDATION TESTS ============

    @Test
    @DisplayName("handleValidationException returns 400 with field errors")
    void handleValidationException_returnsFieldErrors() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        
        FieldError fieldError1 = new FieldError("request", "name", "Name is required");
        FieldError fieldError2 = new FieldError("request", "email", "Email is invalid");
        
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError1, fieldError2));
        
        Map<String, Object> response = handler.handleValidationException(ex);
        
        assertEquals(false, response.get("success"));
        assertEquals("Validation failed", response.get("message"));
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.get("status"));
        
        @SuppressWarnings("unchecked")
        Map<String, String> errors = (Map<String, String>) response.get("error");
        assertEquals("Name is required", errors.get("name"));
        assertEquals("Email is invalid", errors.get("email"));
    }

    // ============ 404 NOT FOUND TESTS ============

    @Test
    @DisplayName("handleNotFoundException returns 404 with endpoint details")
    void handleNotFoundException_returnsEndpointDetails() throws Exception {
        NoHandlerFoundException ex = new NoHandlerFoundException("GET", "/v1/nonexistent", null);
        
        Map<String, Object> response = handler.handleNotFoundException(ex);
        
        assertEquals(false, response.get("success"));
        assertEquals("Endpoint not found", response.get("message"));
        assertEquals(HttpStatus.NOT_FOUND.value(), response.get("status"));
        
        @SuppressWarnings("unchecked")
        Map<String, String> errorDetails = (Map<String, String>) response.get("error");
        assertEquals("/v1/nonexistent", errorDetails.get("endpoint"));
        assertEquals("GET", errorDetails.get("method"));
    }

    // ============ GENERIC 500 TESTS ============

    @Test
    @DisplayName("handleGenericException returns 500 with requestId for debugging")
    void handleGenericException_returnsRequestIdForDebugging() {
        RuntimeException ex = new RuntimeException("Something went wrong");
        
        Map<String, Object> response = handler.handleGenericException(ex);
        
        assertEquals(false, response.get("success"));
        assertEquals("An unexpected error occurred", response.get("message"));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.get("status"));
        assertNotNull(response.get("requestId")); // For debugging
        assertTrue(((String) response.get("error")).contains("request ID"));
    }

    // ============ CONSISTENCY TESTS ============

    @Test
    @DisplayName("All responses include timestamp")
    void allResponses_includeTimestamp() {
        assertNotNull(handler.handleAuthenticationException(new BadCredentialsException("test")).get("timestamp"));
        assertNotNull(handler.handleAccessDeniedException(new AccessDeniedException("test")).get("timestamp"));
        assertNotNull(handler.handleGenericException(new RuntimeException("test")).get("timestamp"));
        assertNotNull(handler.handleInvalidOtpException(new InvalidOtpException("test")).get("timestamp"));
        assertNotNull(handler.handleResourceNotFoundException(new ResourceNotFoundException("test")).get("timestamp"));
    }

    @Test
    @DisplayName("All responses include success=false")
    void allResponses_includeSuccessFalse() {
        assertEquals(false, handler.handleAuthenticationException(new BadCredentialsException("test")).get("success"));
        assertEquals(false, handler.handleAccessDeniedException(new AccessDeniedException("test")).get("success"));
        assertEquals(false, handler.handleGenericException(new RuntimeException("test")).get("success"));
        assertEquals(false, handler.handleInvalidOtpException(new InvalidOtpException("test")).get("success"));
        assertEquals(false, handler.handleRateLimitExceededException(new RateLimitExceededException("test")).get("success"));
    }
}
