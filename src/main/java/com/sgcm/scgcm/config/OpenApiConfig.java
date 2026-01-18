package com.sgcm.scgcm.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "API de Gestión de Citas Médicas",
                version = "1.0.0",
                description = "Esta API permite gestionar el proceso de creación y consulta de citas médicas, " +
                              "así como la administración de especialidades, médicos y turnos disponibles."
        )
)
@SecurityScheme(
        name = "bearerAuth",
        description = "JWT a uthorization token",
        scheme = "bearer",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
}
