package com.playground.dhl.config

import io.swagger.v3.oas.annotations.OpenAPIDefinition
import io.swagger.v3.oas.annotations.info.Info
import org.springframework.context.annotation.Configuration

@Configuration
@OpenAPIDefinition(
    info = Info(
        title = "User Service API",
        version = "v1",
        description = "CRUD APIs for User management"
    )
)
class OpenApiConfig