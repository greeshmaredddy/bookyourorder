package com.bookyourorder.bookyourorder.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.http.HttpMethod;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {
    
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, CorsConfigurationSource corsConfigurationSource) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(HttpStatus.UNAUTHORIZED.value());
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    
                    Map<String, Object> body = new HashMap<>();
                    body.put("success", false);
                    body.put("message", "Unauthorized - Authentication required");
                    body.put("error", authException.getMessage());
                    body.put("timestamp", Instant.now().toString());
                    body.put("status", HttpStatus.UNAUTHORIZED.value());
                    
                    objectMapper.writeValue(response.getOutputStream(), body);
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(HttpStatus.FORBIDDEN.value());
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    
                    Map<String, Object> body = new HashMap<>();
                    body.put("success", false);
                    body.put("message", "Forbidden - Insufficient permissions");
                    body.put("error", accessDeniedException.getMessage());
                    body.put("timestamp", Instant.now().toString());
                    body.put("status", HttpStatus.FORBIDDEN.value());
                    
                    objectMapper.writeValue(response.getOutputStream(), body);
                })
            )
            .authorizeHttpRequests(authz -> authz
                // Allow unauthenticated access to auth endpoints
                .requestMatchers("/v1/auth/**").permitAll()
                // Allow access to Swagger UI and OpenAPI docs
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/v3/api-docs.yaml").permitAll()
                // Allow access to h2-console for development
                .requestMatchers("/h2-console/**").permitAll()
                // Allow public access to BROWSE restaurant endpoint (GET only)
                .requestMatchers(HttpMethod.GET, "/v1/restaurant", "/v1/restaurant/**").permitAll()
                // Allow public access to menu browse endpoints (GET only)
                .requestMatchers(HttpMethod.GET, "/v1/menu/restaurant/**").permitAll()
                // Order endpoints require authentication
                .requestMatchers("/v1/order/**").authenticated()
                // All other requests require authentication
                .anyRequest().authenticated()
            )
            .csrf(csrf -> csrf.disable())
            .headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.disable())
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}
