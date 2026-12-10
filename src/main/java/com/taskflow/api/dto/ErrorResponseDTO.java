package com.taskflow.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Respuesta estandarizada de error de la API")
public record ErrorResponseDTO(
        @Schema(description = "Código de estado HTTP", example = "400")
        int status,

        @Schema(description = "Título descriptivo del error", example = "Error de Validación")
        String error,

        @Schema(description = "Mensaje detallado del error", example = "Uno o más campos enviados en la solicitud contienen valores inválidos.")
        String message,

        @Schema(description = "Ruta de la petición donde ocurrió el error", example = "/api/v1/tasks")
        String path,

        @Schema(description = "Fecha y hora en que ocurrió el error", example = "2026-12-02T19:45:00")
        LocalDateTime timestamp,

        @Schema(description = "Mapa de errores de validación por campo")
        Map<String, String> validationErrors
) {
    public ErrorResponseDTO(int status, String error, String message, String path) {
        this(status, error, message, path, LocalDateTime.now(), null);
    }
}
