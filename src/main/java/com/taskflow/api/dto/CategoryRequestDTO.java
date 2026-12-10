package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos de entrada para crear o actualizar una categoría")
public record CategoryRequestDTO(
        @NotBlank(message = "El nombre de la categoría es obligatorio")
        @Size(max = 50, message = "El nombre de la categoría no puede superar los 50 caracteres")
        @Schema(description = "Nombre único de la categoría", example = "Trabajo", maxLength = 50, requiredMode = Schema.RequiredMode.REQUIRED)
        String name,

        @Size(max = 255, message = "La descripción de la categoría no puede superar los 255 caracteres")
        @Schema(description = "Descripción opcional de la categoría", example = "Tareas relacionadas con proyectos laborales", maxLength = 255)
        String description
) {
}
