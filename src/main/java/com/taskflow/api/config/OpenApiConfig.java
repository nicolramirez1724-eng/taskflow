package com.taskflow.api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI taskflowOpenAPI() {
        final String securitySchemeName = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("TaskFlow API")
                        .version("v1")
                        .description("API REST para la gestión de tareas, categorías, estadísticas y autenticación JWT. "
                                + "El token JWT integra el rol en el campo subject (username:ROL). "
                                + "Matriz de permisos: USER (ver tarea por ID, crear, actualizar y completar tareas; consultar categorías), "
                                + "DEV (listar y gestionar tareas excepto eliminar, consultar categorías y ver estadísticas) y "
                                + "ADMIN (acceso total incluyendo eliminar tareas y crear/actualizar/eliminar categorías)."))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName, new SecurityScheme()
                                .name(securitySchemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Autenticación mediante Token JWT Bearer. El campo subject (sub) del token incluye usuario y rol en formato username:ROL (ADMIN, USER o DEV).")));
    }
}
