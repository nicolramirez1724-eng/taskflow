package com.taskflow.api.controller;

import com.taskflow.api.dto.ErrorResponseDTO;
import com.taskflow.api.dto.TaskStatsResponse;
import com.taskflow.api.service.TaskStatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/stats")
@Tag(name = "Stats", description = "Estadísticas generales de las tareas (roles: DEV, ADMIN)")
public class StatsController {

    private final TaskStatsService taskStatsService;

    public StatsController(TaskStatsService taskStatsService) {
        this.taskStatsService = taskStatsService;
    }

    @GetMapping
    @Operation(
            summary = "Obtener estadísticas",
            description = "Calcula y retorna el resumen de tareas totales, completadas, pendientes y entorno activo. Roles permitidos: DEV, ADMIN (USER no autorizado)."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Estadísticas calculadas correctamente"),
            @ApiResponse(
                    responseCode = "401",
                    description = "No autorizado (token JWT ausente o inválido)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 401,
                                      "error": "No Autorizado",
                                      "message": "Se requiere un token JWT válido para acceder a este recurso.",
                                      "path": "/api/v1/stats",
                                      "timestamp": "2026-12-03T18:30:00"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Acceso denegado (requiere rol DEV o ADMIN)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 403,
                                      "error": "Acceso Denegado",
                                      "message": "No tienes permisos suficientes para acceder a este recurso.",
                                      "path": "/api/v1/stats",
                                      "timestamp": "2026-12-03T19:58:00"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Error interno del servidor",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 500,
                                      "error": "Error Interno del Servidor",
                                      "message": "Ocurrió un error inesperado en el sistema. Por favor contacte al administrador.",
                                      "path": "/api/v1/stats",
                                      "timestamp": "2026-12-02T19:45:00"
                                    }
                                    """)
                    )
            )
    })
    public TaskStatsResponse getStats() {
        return taskStatsService.calculateStats();
    }
}
