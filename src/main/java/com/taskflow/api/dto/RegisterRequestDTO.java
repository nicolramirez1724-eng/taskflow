package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos requeridos para el registro de un nuevo usuario")
public record RegisterRequestDTO(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
        @Schema(description = "Nombre completo del usuario", example = "Juan Pérez", minLength = 2, maxLength = 100, requiredMode = Schema.RequiredMode.REQUIRED)
        String name,

        @NotBlank(message = "El correo electrónico es obligatorio")
        @Email(message = "El correo electrónico no tiene un formato válido")
        @Size(max = 150, message = "El correo electrónico no puede superar los 150 caracteres")
        @Schema(description = "Correo electrónico único del usuario", example = "juan.perez@example.com", maxLength = 150, requiredMode = Schema.RequiredMode.REQUIRED)
        String email,

        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
        @Schema(description = "Nombre de usuario único para iniciar sesión", example = "juanperez", minLength = 3, maxLength = 50, requiredMode = Schema.RequiredMode.REQUIRED)
        String username,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, max = 100, message = "La contraseña debe tener entre 6 y 100 caracteres")
        @Schema(description = "Contraseña del usuario", example = "Secreto123", minLength = 6, maxLength = 100, requiredMode = Schema.RequiredMode.REQUIRED)
        String password,

        @Pattern(
                regexp = "^\\s*(?i)(ADMIN|USER|DEV)\\s*$",
                message = "El rol debe ser ADMIN, USER o DEV"
        )
        @Schema(
                description = "Rol asignado al usuario (ADMIN, USER o DEV). Si se omite, se asigna USER por defecto",
                example = "DEV",
                allowableValues = {"ADMIN", "USER", "DEV"},
                defaultValue = "USER",
                requiredMode = Schema.RequiredMode.NOT_REQUIRED
        )
        String role
) {
    public RegisterRequestDTO(String name, String email, String username, String password) {
        this(name, email, username, password, null);
    }
}
