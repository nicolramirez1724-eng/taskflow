package com.taskflow.api.controller;

import com.taskflow.api.dto.ErrorResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
@Tag(name = "Health", description = "Verificación del estado del servicio")
public class HealthCheckController {

    @GetMapping
    @Operation(summary = "Verificar estado del servicio", description = "Retorna el estado operativo actual de TaskFlow API y la marca de tiempo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Servicio operativo"),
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
                                      "path": "/api/v1/health",
                                      "timestamp": "2026-12-02T19:45:00"
                                    }
                                    """)
                    )
            )
    })
    public Map<String, Object> checkHealth() {
        return Map.of(
                "status", "UP",
                "service", "Taskflow API",
                "timestamp", LocalDateTime.now()
        );
    }

    @GetMapping("/mensaje")
    @Operation(summary = "Eco de mensaje", description = "Retorna el mismo mensaje recibido como parámetro de consulta")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Mensaje retornado correctamente"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parámetro requerido faltante",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 400,
                                      "error": "Parámetro Faltante",
                                      "message": "El parámetro requerido 'mensaje' es obligatorio.",
                                      "path": "/api/v1/health/mensaje",
                                      "timestamp": "2026-12-02T19:45:00"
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
                                      "path": "/api/v1/health/mensaje",
                                      "timestamp": "2026-12-02T19:45:00"
                                    }
                                    """)
                    )
            )
    })
    public String Mensaje(@RequestParam String mensaje) {
        return mensaje;
    }
}
