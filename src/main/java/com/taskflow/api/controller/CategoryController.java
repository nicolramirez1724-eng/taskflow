package com.taskflow.api.controller;

import com.taskflow.api.dto.CategoryRequestDTO;
import com.taskflow.api.dto.CategoryResponseDTO;
import com.taskflow.api.dto.ErrorResponseDTO;
import com.taskflow.api.service.CategoryService;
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
@RequestMapping("/api/v1/categories")
@Tag(name = "Categories", description = "Gestión de categorías de tareas (lectura: USER, DEV, ADMIN; escritura: ADMIN)")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    @Operation(
            summary = "Listar categorías",
            description = "Obtiene el listado completo de categorías registradas. Roles permitidos: USER, DEV, ADMIN."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de categorías obtenida correctamente"),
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
                                      "path": "/api/v1/categories",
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
                                      "path": "/api/v1/categories",
                                      "timestamp": "2026-12-02T19:45:00"
                                    }
                                    """)
                    )
            )
    })
    public ResponseEntity<List<CategoryResponseDTO>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener categoría por ID",
            description = "Busca y retorna una categoría específica según su identificador. Roles permitidos: USER, DEV, ADMIN."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Categoría encontrada"),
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
                                      "path": "/api/v1/categories/abc",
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
                                      "path": "/api/v1/categories/1",
                                      "timestamp": "2026-12-03T18:30:00"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Categoría no encontrada",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 404,
                                      "error": "Recurso No Encontrado",
                                      "message": "Categoría no encontrada con id: 99",
                                      "path": "/api/v1/categories/99",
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
                                      "path": "/api/v1/categories/99",
                                      "timestamp": "2026-12-02T19:45:00"
                                    }
                                    """)
                    )
            )
    })
    public ResponseEntity<CategoryResponseDTO> getCategoryById(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.getCategoryById(id));
    }

    @PostMapping
    @Operation(
            summary = "Crear categoría",
            description = "Registra una nueva categoría validando que su nombre sea único. Rol permitido: exclusivamente ADMIN."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Categoría creada correctamente"),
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
                                      "path": "/api/v1/categories",
                                      "timestamp": "2026-12-02T19:45:00",
                                      "validationErrors": {
                                        "name": "El nombre de la categoría es obligatorio"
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
                                      "path": "/api/v1/categories",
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
                                      "path": "/api/v1/categories",
                                      "timestamp": "2026-12-03T19:58:00"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Ya existe una categoría con el mismo nombre",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 409,
                                      "error": "Conflicto de Recurso",
                                      "message": "Ya existe una categoría con el nombre: Trabajo",
                                      "path": "/api/v1/categories",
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
                                      "path": "/api/v1/categories",
                                      "timestamp": "2026-12-02T19:45:00"
                                    }
                                    """)
                    )
            )
    })
    public ResponseEntity<CategoryResponseDTO> createCategory(@Valid @RequestBody CategoryRequestDTO requestDTO) {
        CategoryResponseDTO createdCategory = categoryService.createCategory(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCategory);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar categoría",
            description = "Actualiza el nombre y la descripción de una categoría existente. Rol permitido: exclusivamente ADMIN."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Categoría actualizada correctamente"),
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
                                      "path": "/api/v1/categories/1",
                                      "timestamp": "2026-12-02T19:45:00",
                                      "validationErrors": {
                                        "name": "El nombre de la categoría es obligatorio"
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
                                      "path": "/api/v1/categories/1",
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
                                      "path": "/api/v1/categories/1",
                                      "timestamp": "2026-12-03T19:58:00"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Categoría no encontrada",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 404,
                                      "error": "Recurso No Encontrado",
                                      "message": "Categoría no encontrada con id: 99",
                                      "path": "/api/v1/categories/99",
                                      "timestamp": "2026-12-02T19:45:00"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Ya existe otra categoría con el mismo nombre",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 409,
                                      "error": "Conflicto de Recurso",
                                      "message": "Ya existe una categoría con el nombre: Trabajo",
                                      "path": "/api/v1/categories/1",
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
                                      "path": "/api/v1/categories/1",
                                      "timestamp": "2026-12-02T19:45:00"
                                    }
                                    """)
                    )
            )
    })
    public ResponseEntity<CategoryResponseDTO> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequestDTO requestDTO
    ) {
        return ResponseEntity.ok(categoryService.updateCategory(id, requestDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar categoría",
            description = "Elimina una categoría existente por su identificador. Rol permitido: exclusivamente ADMIN."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Categoría eliminada correctamente"),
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
                                      "path": "/api/v1/categories/abc",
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
                                      "path": "/api/v1/categories/1",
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
                                      "path": "/api/v1/categories/1",
                                      "timestamp": "2026-12-03T19:58:00"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Categoría no encontrada",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 404,
                                      "error": "Recurso No Encontrado",
                                      "message": "Categoría no encontrada con id: 99",
                                      "path": "/api/v1/categories/99",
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
                                      "path": "/api/v1/categories/99",
                                      "timestamp": "2026-12-02T19:45:00"
                                    }
                                    """)
                    )
            )
    })
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
