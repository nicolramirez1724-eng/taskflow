package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "Resumen estadístico del estado de las tareas")
public class TaskStatsResponse {
    @Schema(description = "Cantidad total de tareas registradas", example = "10")
    private final int totalTasks;

    @Schema(description = "Cantidad de tareas completadas", example = "4")
    private final int completedTasks;

    @Schema(description = "Cantidad de tareas pendientes", example = "6")
    private final int pendingTasks;

    @Schema(description = "Nombre del entorno de ejecución configurado", example = "Desarrollo Local (MySQL)")
    private final String environment;

    @Schema(description = "Fecha y hora de generación de las estadísticas", example = "2026-12-01T19:30:00")
    private final LocalDateTime generatedAt;

    public TaskStatsResponse(int total, int completed, int pending, String environment) {
        this.totalTasks = total;
        this.completedTasks = completed;
        this.pendingTasks = pending;
        this.environment = environment;
        this.generatedAt = LocalDateTime.now();
    }
}
