package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta de autenticación con token JWT, rol asignado y datos del usuario")
public record AuthResponseDTO(
        @Schema(
                description = "Token JWT firmado cuyo subject (sub) tiene el formato username:ROL (ej. juanperez:DEV) y claim role",
                example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqdWFucGVyZXo6REVWIiwicm9sZSI6IkRFViJ9.signature"
        )
        String token,

        @Schema(description = "Tipo de token de autorización", example = "Bearer")
        String tokenType,

        @Schema(description = "Nombre de usuario autenticado", example = "juanperez")
        String username,

        @Schema(description = "Nombre completo del usuario", example = "Juan Pérez")
        String name,

        @Schema(description = "Correo electrónico del usuario", example = "juan.perez@example.com")
        String email,

        @Schema(
                description = "Rol asignado al usuario (ADMIN, USER o DEV)",
                example = "DEV",
                allowableValues = {"ADMIN", "USER", "DEV"}
        )
        String role,

        @Schema(description = "Tiempo de expiración del token en milisegundos", example = "28800000")
        long expiresIn
) {
}
