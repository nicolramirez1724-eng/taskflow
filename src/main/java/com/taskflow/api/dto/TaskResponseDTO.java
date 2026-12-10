package com.taskflow.api.dto;

import com.taskflow.api.model.Task;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Representación de salida de una tarea")
public record TaskResponseDTO(
        @Schema(description = "Identificador único de la tarea", example = "1")
        Long id,

        @Schema(description = "Título de la tarea", example = "Documentar API con OpenAPI")
        String title,

        @Schema(description = "Descripción detallada de la tarea", example = "Agregar anotaciones OpenAPI y habilitar Swagger UI")
        String description,

        @Schema(description = "Indica si la tarea ha sido completada", example = "false")
        boolean completed,

        @Schema(description = "Fecha y hora de creación de la tarea", example = "2026-12-01T19:30:00")
        LocalDateTime createdAt
) {
    public static TaskResponseDTO fromEntity(Task task) {
        return new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.isCompleted(),
                task.getCreatedAt()
        );
    }
}
