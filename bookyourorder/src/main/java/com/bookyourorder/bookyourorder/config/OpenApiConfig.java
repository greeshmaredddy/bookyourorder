package com.bookyourorder.bookyourorder.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI/Swagger configuration for API documentation.
 * Access Swagger UI at: /swagger-ui.html or /swagger-ui/index.html
 * Access OpenAPI JSON at: /v3/api-docs
 * Access OpenAPI YAML at: /v3/api-docs.yaml
 */
@Configuration
public class OpenApiConfig {

    @Value("${app.api.version:v1}")
    private String apiVersion;

    @Bean
    public OpenAPI bookYourOrderOpenAPI() {
        final String securitySchemeName = "bearerAuth";
        
        return new OpenAPI()
            .info(new Info()
                .title("BookYourOrder API")
                .description("""
                    ## Restaurant Ordering & Management Platform API
                    
                    This API provides endpoints for:
                    - **Authentication**: OTP-based phone authentication with JWT tokens
                    - **Restaurant Management**: Create, update, and browse restaurants
                    - **Menu Management**: Manage menu items with images
                    - **Order Management**: Place, track, and manage orders
                    - **Payment Integration**: Razorpay payment processing
                    - **Settlement**: Restaurant payment settlements
                    
                    ### Authentication
                    Most endpoints require JWT authentication. Include the token in the `Authorization` header:
                    ```
                    Authorization: Bearer <your-jwt-token>
                    ```
                    
                    ### Public Endpoints (No Auth Required)
                    - `POST /v1/auth/send-otp` - Send OTP
                    - `POST /v1/auth/verify-otp` - Verify OTP and get JWT
                    - `GET /v1/restaurant/**` - Browse restaurants
                    - `GET /v1/menu/restaurant/**` - Browse menus
                    
                    ### Roles
                    - **CUSTOMER**: Place orders, view own orders
                    - **RESTAURANT_OWNER**: Manage own restaurants, menus, view orders
                    - **WAITER**: View and update orders for assigned restaurant
                    - **ADMIN**: Full access to all resources
                    """)
                .version(apiVersion)
                .contact(new Contact()
                    .name("BookYourOrder Support")
                    .email("support@bookyourorder.com")
                    .url("https://bookyourorder.com"))
                .license(new License()
                    .name("MIT License")
                    .url("https://opensource.org/licenses/MIT")))
            .servers(List.of(
                new Server()
                    .url("http://localhost:8080")
                    .description("Local Development Server"),
                new Server()
                    .url("https://api.bookyourorder.com")
                    .description("Production Server")))
            .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
            .components(new Components()
                .addSecuritySchemes(securitySchemeName, new SecurityScheme()
                    .name(securitySchemeName)
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .description("Enter your JWT token obtained from `/v1/auth/verify-otp`")));
    }
}
