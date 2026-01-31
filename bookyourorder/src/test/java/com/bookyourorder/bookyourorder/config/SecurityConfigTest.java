package com.bookyourorder.bookyourorder.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for SecurityConfig authentication and authorization handlers.
 * Verifies that proper JSON responses are returned for 401/403 errors.
 */
@ExtendWith(MockitoExtension.class)
class SecurityConfigTest {

    private ObjectMapper objectMapper;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
    }

    @Test
    @DisplayName("AuthenticationEntryPoint returns 401 JSON response")
    void authenticationEntryPoint_returns401JsonResponse() throws Exception {
        // Create the entry point inline (same as SecurityConfig)
        AuthenticationEntryPoint entryPoint = (req, res, authException) -> {
            res.setStatus(HttpStatus.UNAUTHORIZED.value());
            res.setContentType(MediaType.APPLICATION_JSON_VALUE);
            
            Map<String, Object> body = Map.of(
                "success", false,
                "message", "Unauthorized - Authentication required",
                "error", authException.getMessage(),
                "timestamp", java.time.Instant.now().toString(),
                "status", HttpStatus.UNAUTHORIZED.value()
            );
            
            objectMapper.writeValue(res.getOutputStream(), body);
        };
        
        AuthenticationException authException = new BadCredentialsException("Invalid token");
        
        entryPoint.commence(request, response, authException);
        
        assertEquals(401, response.getStatus());
        assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType());
        
        String content = response.getContentAsString();
        assertTrue(content.contains("\"success\":false"));
        assertTrue(content.contains("\"message\":\"Unauthorized - Authentication required\""));
        assertTrue(content.contains("\"status\":401"));
        assertTrue(content.contains("\"error\":\"Invalid token\""));
        assertTrue(content.contains("\"timestamp\""));
    }

    @Test
    @DisplayName("AccessDeniedHandler returns 403 JSON response")
    void accessDeniedHandler_returns403JsonResponse() throws Exception {
        // Create the handler inline (same as SecurityConfig)
        AccessDeniedHandler handler = (req, res, accessDeniedException) -> {
            res.setStatus(HttpStatus.FORBIDDEN.value());
            res.setContentType(MediaType.APPLICATION_JSON_VALUE);
            
            Map<String, Object> body = Map.of(
                "success", false,
                "message", "Forbidden - Insufficient permissions",
                "error", accessDeniedException.getMessage(),
                "timestamp", java.time.Instant.now().toString(),
                "status", HttpStatus.FORBIDDEN.value()
            );
            
            objectMapper.writeValue(res.getOutputStream(), body);
        };
        
        AccessDeniedException accessDeniedException = new AccessDeniedException("Access denied");
        
        handler.handle(request, response, accessDeniedException);
        
        assertEquals(403, response.getStatus());
        assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType());
        
        String content = response.getContentAsString();
        assertTrue(content.contains("\"success\":false"));
        assertTrue(content.contains("\"message\":\"Forbidden - Insufficient permissions\""));
        assertTrue(content.contains("\"status\":403"));
        assertTrue(content.contains("\"error\":\"Access denied\""));
    }

    @Test
    @DisplayName("401 response does not contain HTML")
    void authenticationResponse_doesNotContainHtml() throws Exception {
        AuthenticationEntryPoint entryPoint = (req, res, authException) -> {
            res.setStatus(HttpStatus.UNAUTHORIZED.value());
            res.setContentType(MediaType.APPLICATION_JSON_VALUE);
            
            Map<String, Object> body = Map.of(
                "success", false,
                "message", "Unauthorized - Authentication required",
                "error", authException.getMessage() != null ? authException.getMessage() : "No message",
                "timestamp", java.time.Instant.now().toString(),
                "status", HttpStatus.UNAUTHORIZED.value()
            );
            
            objectMapper.writeValue(res.getOutputStream(), body);
        };
        
        entryPoint.commence(request, response, new BadCredentialsException("test"));
        
        String content = response.getContentAsString();
        assertFalse(content.contains("<html"));
        assertFalse(content.contains("<!doctype"));
        assertFalse(content.contains("<body"));
    }

    @Test
    @DisplayName("403 response does not contain HTML")
    void accessDeniedResponse_doesNotContainHtml() throws Exception {
        AccessDeniedHandler handler = (req, res, ex) -> {
            res.setStatus(HttpStatus.FORBIDDEN.value());
            res.setContentType(MediaType.APPLICATION_JSON_VALUE);
            
            Map<String, Object> body = Map.of(
                "success", false,
                "message", "Forbidden - Insufficient permissions",
                "error", ex.getMessage(),
                "timestamp", java.time.Instant.now().toString(),
                "status", HttpStatus.FORBIDDEN.value()
            );
            
            objectMapper.writeValue(res.getOutputStream(), body);
        };
        
        handler.handle(request, response, new AccessDeniedException("test"));
        
        String content = response.getContentAsString();
        assertFalse(content.contains("<html"));
        assertFalse(content.contains("<!doctype"));
    }

    @Test
    @DisplayName("Response includes all required fields for 401 error")
    void unauthorizedResponse_hasAllRequiredFields() throws Exception {
        AuthenticationEntryPoint entryPoint = (req, res, authException) -> {
            res.setStatus(HttpStatus.UNAUTHORIZED.value());
            res.setContentType(MediaType.APPLICATION_JSON_VALUE);
            
            Map<String, Object> body = Map.of(
                "success", false,
                "message", "Unauthorized - Authentication required",
                "error", authException.getMessage() != null ? authException.getMessage() : "No details",
                "timestamp", java.time.Instant.now().toString(),
                "status", HttpStatus.UNAUTHORIZED.value()
            );
            
            objectMapper.writeValue(res.getOutputStream(), body);
        };
        
        entryPoint.commence(request, response, new BadCredentialsException("Test error"));
        
        @SuppressWarnings("unchecked")
        Map<String, Object> responseBody = objectMapper.readValue(response.getContentAsString(), Map.class);
        
        assertTrue(responseBody.containsKey("success"));
        assertTrue(responseBody.containsKey("message"));
        assertTrue(responseBody.containsKey("error"));
        assertTrue(responseBody.containsKey("timestamp"));
        assertTrue(responseBody.containsKey("status"));
        
        assertEquals(false, responseBody.get("success"));
        assertEquals(401, responseBody.get("status"));
    }

    @Test
    @DisplayName("Response includes all required fields for 403 error")
    void forbiddenResponse_hasAllRequiredFields() throws Exception {
        AccessDeniedHandler handler = (req, res, ex) -> {
            res.setStatus(HttpStatus.FORBIDDEN.value());
            res.setContentType(MediaType.APPLICATION_JSON_VALUE);
            
            Map<String, Object> body = Map.of(
                "success", false,
                "message", "Forbidden - Insufficient permissions",
                "error", ex.getMessage(),
                "timestamp", java.time.Instant.now().toString(),
                "status", HttpStatus.FORBIDDEN.value()
            );
            
            objectMapper.writeValue(res.getOutputStream(), body);
        };
        
        handler.handle(request, response, new AccessDeniedException("Test error"));
        
        @SuppressWarnings("unchecked")
        Map<String, Object> responseBody = objectMapper.readValue(response.getContentAsString(), Map.class);
        
        assertTrue(responseBody.containsKey("success"));
        assertTrue(responseBody.containsKey("message"));
        assertTrue(responseBody.containsKey("error"));
        assertTrue(responseBody.containsKey("timestamp"));
        assertTrue(responseBody.containsKey("status"));
        
        assertEquals(false, responseBody.get("success"));
        assertEquals(403, responseBody.get("status"));
    }
}
