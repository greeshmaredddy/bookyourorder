package com.bookyourorder.bookyourorder.common.exception;

import com.bookyourorder.bookyourorder.user.exception.InvalidOtpException;
import com.bookyourorder.bookyourorder.user.exception.OtpExpiredException;
import com.bookyourorder.bookyourorder.user.exception.OtpSendException;
import com.bookyourorder.bookyourorder.user.exception.RateLimitExceededException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Global REST Exception Handler
 * Handles ALL exceptions globally at the REST layer using @RestControllerAdvice
 * This ensures JSON responses for ALL error scenarios
 * Provides consistent error format with request tracking
 */
@RestControllerAdvice
@Slf4j
@Order(1)
public class GlobalExceptionHandler {
    
    // ============ AUTHENTICATION & AUTHORIZATION (401/403) ============
    
    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Map<String, Object> handleAuthenticationException(AuthenticationException ex) {
        log.warn("Authentication failed: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, "Unauthorized - Authentication required",
            ex.getMessage() != null ? ex.getMessage() : "Missing or invalid JWT token");
    }
    
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Map<String, Object> handleAccessDeniedException(AccessDeniedException ex) {
        log.warn("Access denied: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.FORBIDDEN, "Access denied - insufficient permissions", ex.getMessage());
    }
    
    // ============ OTP & RATE LIMITING EXCEPTIONS ============
    
    @ExceptionHandler(InvalidOtpException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleInvalidOtpException(InvalidOtpException ex) {
        log.warn("Invalid OTP: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "OTP verification failed", ex.getMessage());
    }
    
    @ExceptionHandler(OtpExpiredException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleOtpExpiredException(OtpExpiredException ex) {
        log.warn("OTP expired: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "OTP has expired", ex.getMessage());
    }
    
    @ExceptionHandler(OtpSendException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Map<String, Object> handleOtpSendException(OtpSendException ex) {
        log.error("Failed to send OTP: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.SERVICE_UNAVAILABLE, "SMS service unavailable", ex.getMessage());
    }
    
    @ExceptionHandler(RateLimitExceededException.class)
    @ResponseStatus(HttpStatus.TOO_MANY_REQUESTS)
    public Map<String, Object> handleRateLimitExceededException(RateLimitExceededException ex) {
        log.warn("Rate limit exceeded: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.TOO_MANY_REQUESTS, "Too many requests", ex.getMessage());
    }
    
    // ============ RESOURCE & BUSINESS EXCEPTIONS (400/404) ============
    
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Object> handleResourceNotFoundException(ResourceNotFoundException ex) {
        log.warn("Resource not found: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.NOT_FOUND, "Resource not found", ex.getMessage());
    }
    
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleBusinessException(BusinessException ex) {
        log.warn("Business error: {}", ex.getMessage());
        Map<String, Object> response = buildErrorResponse(HttpStatus.BAD_REQUEST, "Business rule violation", ex.getMessage());
        response.put("errorCode", ex.getErrorCode());
        return response;
    }
    
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleIllegalArgumentException(IllegalArgumentException ex) {
        log.warn("Invalid argument: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid request parameter", ex.getMessage());
    }
    
    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> handleIllegalStateException(IllegalStateException ex) {
        log.warn("Invalid state: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.CONFLICT, "Operation not allowed in current state", ex.getMessage());
    }
    
    // ============ VALIDATION EXCEPTIONS (400) ============
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleValidationException(MethodArgumentNotValidException ex) {
        log.warn("Validation error");
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> 
            errors.put(error.getField(), error.getDefaultMessage())
        );
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Validation failed", errors);
    }
    
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleMissingParamException(MissingServletRequestParameterException ex) {
        log.warn("Missing parameter: {}", ex.getParameterName());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Missing required parameter", 
            String.format("Parameter '%s' of type '%s' is required", ex.getParameterName(), ex.getParameterType()));
    }
    
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleTypeMismatchException(MethodArgumentTypeMismatchException ex) {
        log.warn("Type mismatch for parameter: {}", ex.getName());
        String requiredType = ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown";
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid parameter type", 
            String.format("Parameter '%s' should be of type '%s'", ex.getName(), requiredType));
    }
    
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleMessageNotReadableException(HttpMessageNotReadableException ex) {
        log.warn("Malformed JSON request: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Malformed JSON request", "Request body is invalid or missing");
    }
    
    // ============ HTTP ERRORS (405/415) ============
    
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public Map<String, Object> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        log.warn("Method not allowed: {}", ex.getMethod());
        return buildErrorResponse(HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed", 
            String.format("HTTP method '%s' is not supported. Supported methods: %s", 
                ex.getMethod(), String.join(", ", ex.getSupportedMethods() != null ? ex.getSupportedMethods() : new String[]{})));
    }
    
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    @ResponseStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    public Map<String, Object> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex) {
        log.warn("Media type not supported: {}", ex.getContentType());
        return buildErrorResponse(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported media type", 
            String.format("Content-Type '%s' is not supported", ex.getContentType()));
    }
    
    // ============ FILE UPLOAD ERRORS ============
    
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
    public Map<String, Object> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException ex) {
        log.warn("File upload too large: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.PAYLOAD_TOO_LARGE, "File too large", 
            "The uploaded file exceeds the maximum allowed size");
    }
    
    // ============ DATABASE ERRORS ============
    
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        log.error("Database constraint violation: {}", ex.getMessage());
        String message = "Database constraint violation";
        if (ex.getMessage() != null && ex.getMessage().contains("Duplicate")) {
            message = "A record with this value already exists";
        }
        return buildErrorResponse(HttpStatus.CONFLICT, "Data conflict", message);
    }
    
    // ============ 404 NOT FOUND ============
    
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Object> handleNotFoundException(NoHandlerFoundException ex) {
        log.warn("Endpoint not found: {} {}", ex.getHttpMethod(), ex.getRequestURL());
        Map<String, String> errorDetails = new HashMap<>();
        errorDetails.put("endpoint", ex.getRequestURL());
        errorDetails.put("method", ex.getHttpMethod());
        return buildErrorResponse(HttpStatus.NOT_FOUND, "Endpoint not found", errorDetails);
    }
    
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Object> handleNoResourceFoundException(NoResourceFoundException ex) {
        log.warn("Resource not found: {}", ex.getResourcePath());
        Map<String, String> errorDetails = new HashMap<>();
        errorDetails.put("endpoint", ex.getResourcePath());
        errorDetails.put("method", ex.getHttpMethod().name());
        return buildErrorResponse(HttpStatus.NOT_FOUND, "Endpoint not found", errorDetails);
    }
    
    // ============ GENERIC EXCEPTION (500) - CATCH ALL ============
    
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, Object> handleGenericException(Exception ex) {
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        log.error("Unexpected error [requestId={}]: ", requestId, ex);
        
        Map<String, Object> response = buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, 
            "An unexpected error occurred", "Please contact support with request ID: " + requestId);
        response.put("requestId", requestId);
        return response;
    }
    
    // ============ HELPER METHOD ============
    
    private Map<String, Object> buildErrorResponse(HttpStatus status, String message, Object error) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        response.put("error", error);
        response.put("timestamp", LocalDateTime.now());
        response.put("status", status.value());
        return response;
    }
}
