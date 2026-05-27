package com.arogya.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI configuration.
 * Access at: http://localhost:8080/swagger-ui/index.html
 */
@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "AROGYA - Mental Health Support System API",
        version = "1.0.0",
        description = "Complete REST API documentation for the AROGYA Mental Health Support System. " +
                      "Includes authentication, mood tracking, assessments, appointments, community, and wellness APIs.",
        contact = @Contact(name = "AROGYA Team", email = "support@arogya.com")
    )
)
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    description = "Enter your JWT token obtained from /auth/login"
)
public class SwaggerConfig {
    // Configuration is handled via annotations above
}
