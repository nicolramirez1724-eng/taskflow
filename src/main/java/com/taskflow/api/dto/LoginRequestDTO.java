package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciales de acceso para iniciar sesión")
public record LoginRequestDTO(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Schema(description = "Nombre de usuario registrado (ej. admin con rol ADMIN, o cualquier usuario registrado)", example = "admin", requiredMode = Schema.RequiredMode.REQUIRED)
        String username,

        @NotBlank(message = "La contraseña es obligatoria")
        @Schema(description = "Contraseña del usuario", example = "admin123", requiredMode = Schema.RequiredMode.REQUIRED)
        String password
) {
}
