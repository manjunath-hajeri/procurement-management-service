package com.manjunath.procurement.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Procurement Management API",
        version = "1.0.0",
        description = "REST API for managing vendors, purchase orders, and approvals",
        contact = @Contact(
            name = "Manjunath Hajeri",
            email = "hajerimanjunath1991@gmail.com",
            url = "https://linkedin.com/in/manjunath-hajeri-9985a392"
        )
    )
)
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
public class OpenApiConfig {
}
