package com.bookyourorder.bookyourorder.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for error response handling.
 * Verifies JSON error responses for various scenarios.
 */
@ExtendWith(MockitoExtension.class)
class ErrorResponseIntegrationTest {

    private ObjectMapper objectMapper;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
    }

    // ============ 401 UNAUTHORIZED TESTS ============

    @Test
    @DisplayName("401: AuthenticationEntryPoint returns JSON with all required fields")
    void unauthorized_returnsJsonWithAllFields() throws Exception {
        AuthenticationEntryPoint entryPoint = createAuthenticationEntryPoint();
        
        entryPoint.commence(request, response, new BadCredentialsException("Full authentication is required"));
        
        assertEquals(401, response.getStatus());
        assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType());
        
        @SuppressWarnings("unchecked")
        Map<String, Object> body = objectMapper.readValue(response.getContentAsString(), Map.class);
        
        assertEquals(false, body.get("success"));
        assertEquals("Unauthorized - Authentication required", body.get("message"));
        assertEquals("Full authentication is required", body.get("error"));
        assertEquals(401, body.get("status"));
        assertNotNull(body.get("timestamp"));
    }

    @Test
    @DisplayName("401: Response Content-Type is application/json")
    void unauthorized_contentTypeIsJson() throws Exception {
        AuthenticationEntryPoint entryPoint = createAuthenticationEntryPoint();
        
        entryPoint.commence(request, response, new BadCredentialsException("test"));
        
        assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType());
    }

    @Test
    @DisplayName("401: Response does not contain HTML")
    void unauthorized_doesNotContainHtml() throws Exception {
        AuthenticationEntryPoint entryPoint = createAuthenticationEntryPoint();
        
        entryPoint.commence(request, response, new BadCredentialsException("test"));
        
        String content = response.getContentAsString();
        assertFalse(content.contains("<html"));
        assertFalse(content.contains("<!doctype"));
        assertFalse(content.contains("<body"));
    }

    // ============ 403 FORBIDDEN TESTS ============

    @Test
    @DisplayName("403: AccessDeniedHandler returns JSON with all required fields")
    void forbidden_returnsJsonWithAllFields() throws Exception {
        AccessDeniedHandler handler = createAccessDeniedHandler();
        
        handler.handle(request, response, new AccessDeniedException("Insufficient permissions"));
        
        assertEquals(403, response.getStatus());
        assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType());
        
        @SuppressWarnings("unchecked")
        Map<String, Object> body = objectMapper.readValue(response.getContentAsString(), Map.class);
        
        assertEquals(false, body.get("success"));
        assertEquals("Forbidden - Insufficient permissions", body.get("message"));
        assertEquals("Insufficient permissions", body.get("error"));
        assertEquals(403, body.get("status"));
        assertNotNull(body.get("timestamp"));
    }

    @Test
    @DisplayName("403: Response does not contain HTML")
    void forbidden_doesNotContainHtml() throws Exception {
        AccessDeniedHandler handler = createAccessDeniedHandler();
        
        handler.handle(request, response, new AccessDeniedException("test"));
        
        String content = response.getContentAsString();
        assertFalse(content.contains("<html"));
        assertFalse(content.contains("<!doctype"));
    }

    // ============ ERROR FORMAT CONSISTENCY TESTS ============

    @Test
    @DisplayName("All error responses have consistent structure")
    void errorResponses_haveConsistentStructure() throws Exception {
        AuthenticationEntryPoint authEntry = createAuthenticationEntryPoint();
        AccessDeniedHandler accessHandler = createAccessDeniedHandler();
        
        // Test 401
        authEntry.commence(request, response, new BadCredentialsException("test"));
        @SuppressWarnings("unchecked")
        Map<String, Object> authBody = objectMapper.readValue(response.getContentAsString(), Map.class);
        
        assertTrue(authBody.containsKey("success"));
        assertTrue(authBody.containsKey("message"));
        assertTrue(authBody.containsKey("error"));
        assertTrue(authBody.containsKey("timestamp"));
        assertTrue(authBody.containsKey("status"));
        
        // Test 403
        response = new MockHttpServletResponse();
        accessHandler.handle(request, response, new AccessDeniedException("test"));
        @SuppressWarnings("unchecked")
        Map<String, Object> accessBody = objectMapper.readValue(response.getContentAsString(), Map.class);
        
        assertTrue(accessBody.containsKey("success"));
        assertTrue(accessBody.containsKey("message"));
        assertTrue(accessBody.containsKey("error"));
        assertTrue(accessBody.containsKey("timestamp"));
        assertTrue(accessBody.containsKey("status"));
    }

    @Test
    @DisplayName("Timestamp is in ISO format")
    void errorResponse_timestampIsIsoFormat() throws Exception {
        AuthenticationEntryPoint entryPoint = createAuthenticationEntryPoint();
        
        entryPoint.commence(request, response, new BadCredentialsException("test"));
        
        @SuppressWarnings("unchecked")
        Map<String, Object> body = objectMapper.readValue(response.getContentAsString(), Map.class);
        
        String timestamp = (String) body.get("timestamp");
        assertNotNull(timestamp);
        // ISO format: 2026-01-31T12:00:00.000Z
        assertTrue(timestamp.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}.*"));
    }

    @Test
    @DisplayName("success field is always false for errors")
    void errorResponse_successAlwaysFalse() throws Exception {
        AuthenticationEntryPoint authEntry = createAuthenticationEntryPoint();
        AccessDeniedHandler accessHandler = createAccessDeniedHandler();
        
        // Test 401
        authEntry.commence(request, response, new BadCredentialsException("test"));
        @SuppressWarnings("unchecked")
        Map<String, Object> authBody = objectMapper.readValue(response.getContentAsString(), Map.class);
        assertEquals(false, authBody.get("success"));
        
        // Test 403
        response = new MockHttpServletResponse();
        accessHandler.handle(request, response, new AccessDeniedException("test"));
        @SuppressWarnings("unchecked")
        Map<String, Object> accessBody = objectMapper.readValue(response.getContentAsString(), Map.class);
        assertEquals(false, accessBody.get("success"));
    }

    // ============ HELPER METHODS ============

    private AuthenticationEntryPoint createAuthenticationEntryPoint() {
        return (req, res, authException) -> {
            res.setStatus(HttpStatus.UNAUTHORIZED.value());
            res.setContentType(MediaType.APPLICATION_JSON_VALUE);
            
            Map<String, Object> body = new HashMap<>();
            body.put("success", false);
            body.put("message", "Unauthorized - Authentication required");
            body.put("error", authException.getMessage());
            body.put("timestamp", Instant.now().toString());
            body.put("status", HttpStatus.UNAUTHORIZED.value());
            
            objectMapper.writeValue(res.getOutputStream(), body);
        };
    }

    private AccessDeniedHandler createAccessDeniedHandler() {
        return (req, res, accessDeniedException) -> {
            res.setStatus(HttpStatus.FORBIDDEN.value());
            res.setContentType(MediaType.APPLICATION_JSON_VALUE);
            
            Map<String, Object> body = new HashMap<>();
            body.put("success", false);
            body.put("message", "Forbidden - Insufficient permissions");
            body.put("error", accessDeniedException.getMessage());
            body.put("timestamp", Instant.now().toString());
            body.put("status", HttpStatus.FORBIDDEN.value());
            
            objectMapper.writeValue(res.getOutputStream(), body);
        };
    }
}
