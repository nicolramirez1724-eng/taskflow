package com.taskflow.api.controller;

import com.taskflow.api.dto.ErrorResponseDTO;
import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks")
@Tag(name = "Tasks", description = "Gestión de tareas con control de acceso por rol (USER, DEV, ADMIN)")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    @Operation(
            summary = "Listar tareas",
            description = "Obtiene las tareas registradas con filtros opcionales por estado de completado y búsqueda por título. Roles permitidos: DEV, ADMIN (USER no autorizado)."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de tareas obtenida correctamente"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parámetros de consulta inválidos",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 400,
                                      "error": "Parámetro Inválido",
                                      "message": "Valor inválido para el parámetro 'completed'.",
                                      "path": "/api/v1/tasks",
                                      "timestamp": "2026-12-02T19:45:00"
                                    }
                                    """)
                    )
            ),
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
                                      "path": "/api/v1/tasks",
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
                                      "path": "/api/v1/tasks",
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
                                      "path": "/api/v1/tasks",
                                      "timestamp": "2026-12-02T19:45:00"
                                    }
                                    """)
                    )
            )
    })
    public ResponseEntity<List<TaskResponseDTO>> getAllTasks(
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String title
    ) {
        String searchQuery = search != null ? search : title;
        return ResponseEntity.ok(taskService.getAllTasks(completed, searchQuery));
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener tarea por ID",
            description = "Busca y retorna una tarea específica según su identificador. Roles permitidos: USER, DEV, ADMIN."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tarea encontrada"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Identificador inválido",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 400,
                                      "error": "Parámetro Inválido",
                                      "message": "Valor inválido para el parámetro 'id'.",
                                      "path": "/api/v1/tasks/abc",
                                      "timestamp": "2026-12-02T19:45:00"
                                    }
                                    """)
                    )
            ),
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
                                      "path": "/api/v1/tasks/1",
                                      "timestamp": "2026-12-03T18:30:00"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Tarea no encontrada",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 404,
                                      "error": "Recurso No Encontrado",
                                      "message": "Tarea no encontrada con id: 99",
                                      "path": "/api/v1/tasks/99",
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
                                      "path": "/api/v1/tasks/99",
                                      "timestamp": "2026-12-02T19:45:00"
                                    }
                                    """)
                    )
            )
    })
    public ResponseEntity<TaskResponseDTO> getTaskById(@PathVariable Long id) {
        TaskResponseDTO task = taskService.getTaskById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada con id: " + id));
        return ResponseEntity.ok(task);
    }

    @PostMapping
    @Operation(
            summary = "Crear tarea",
            description = "Registra una nueva tarea en el sistema. Roles permitidos: USER, DEV, ADMIN."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tarea creada correctamente"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos de entrada inválidos",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 400,
                                      "error": "Error de Validación",
                                      "message": "Uno o más campos enviados en la solicitud contienen valores inválidos.",
                                      "path": "/api/v1/tasks",
                                      "timestamp": "2026-12-02T19:45:00",
                                      "validationErrors": {
                                        "title": "El título de la tarea no puede estar vacío"
                                      }
                                    }
                                    """)
                    )
            ),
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
                                      "path": "/api/v1/tasks",
                                      "timestamp": "2026-12-03T18:30:00"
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
                                      "path": "/api/v1/tasks",
                                      "timestamp": "2026-12-02T19:45:00"
                                    }
                                    """)
                    )
            )
    })
    public ResponseEntity<TaskResponseDTO> createTask(@Valid @RequestBody TaskRequestDTO requestDTO) {
        TaskResponseDTO createdTask = taskService.createTask(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar tarea",
            description = "Actualiza el título y la descripción de una tarea existente. Roles permitidos: USER, DEV, ADMIN."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tarea actualizada correctamente"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos de entrada o identificador inválidos",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 400,
                                      "error": "Error de Validación",
                                      "message": "Uno o más campos enviados en la solicitud contienen valores inválidos.",
                                      "path": "/api/v1/tasks/1",
                                      "timestamp": "2026-12-02T19:45:00",
                                      "validationErrors": {
                                        "title": "El título debe tener entre 3 y 100 caracteres"
                                      }
                                    }
                                    """)
                    )
            ),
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
                                      "path": "/api/v1/tasks/1",
                                      "timestamp": "2026-12-03T18:30:00"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Tarea no encontrada",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 404,
                                      "error": "Recurso No Encontrado",
                                      "message": "Tarea no encontrada con id: 99",
                                      "path": "/api/v1/tasks/99",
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
                                      "path": "/api/v1/tasks/1",
                                      "timestamp": "2026-12-02T19:45:00"
                                    }
                                    """)
                    )
            )
    })
    public ResponseEntity<TaskResponseDTO> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequestDTO requestDTO
    ) {
        TaskResponseDTO updatedTask = taskService.updateTask(id, requestDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada con id: " + id));
        return ResponseEntity.ok(updatedTask);
    }

    @PatchMapping("/{id}/complete")
    @Operation(
            summary = "Completar tarea",
            description = "Marca una tarea existente como completada. Roles permitidos: USER, DEV, ADMIN."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tarea marcada como completada"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Identificador inválido",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 400,
                                      "error": "Parámetro Inválido",
                                      "message": "Valor inválido para el parámetro 'id'.",
                                      "path": "/api/v1/tasks/abc/complete",
                                      "timestamp": "2026-12-02T19:45:00"
                                    }
                                    """)
                    )
            ),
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
                                      "path": "/api/v1/tasks/1/complete",
                                      "timestamp": "2026-12-03T18:30:00"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Tarea no encontrada",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 404,
                                      "error": "Recurso No Encontrado",
                                      "message": "Tarea no encontrada con id: 99",
                                      "path": "/api/v1/tasks/99/complete",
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
                                      "path": "/api/v1/tasks/99/complete",
                                      "timestamp": "2026-12-02T19:45:00"
                                    }
                                    """)
                    )
            )
    })
    public ResponseEntity<TaskResponseDTO> markAsCompleted(@PathVariable Long id) {
        TaskResponseDTO updatedTask = taskService.markAsCompleted(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada con id: " + id));
        return ResponseEntity.ok(updatedTask);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar tarea",
            description = "Elimina una tarea existente por su identificador. Rol permitido: exclusivamente ADMIN."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Tarea eliminada correctamente"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Identificador inválido",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 400,
                                      "error": "Parámetro Inválido",
                                      "message": "Valor inválido para el parámetro 'id'.",
                                      "path": "/api/v1/tasks/abc",
                                      "timestamp": "2026-12-02T19:45:00"
                                    }
                                    """)
                    )
            ),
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
                                      "path": "/api/v1/tasks/1",
                                      "timestamp": "2026-12-03T18:30:00"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Acceso denegado (requiere rol ADMIN)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 403,
                                      "error": "Acceso Denegado",
                                      "message": "No tienes permisos suficientes para acceder a este recurso.",
                                      "path": "/api/v1/tasks/1",
                                      "timestamp": "2026-12-03T19:58:00"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Tarea no encontrada",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 404,
                                      "error": "Recurso No Encontrado",
                                      "message": "Tarea no encontrada con id: 99",
                                      "path": "/api/v1/tasks/99",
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
                                      "path": "/api/v1/tasks/99",
                                      "timestamp": "2026-12-02T19:45:00"
                                    }
                                    """)
                    )
            )
    })
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        if (taskService.deleteTask(id)) {
            return ResponseEntity.noContent().build();
        }
        throw new ResourceNotFoundException("Tarea no encontrada con id: " + id);
    }
}
