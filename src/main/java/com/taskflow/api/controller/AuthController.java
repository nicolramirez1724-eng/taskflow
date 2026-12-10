package com.taskflow.api.controller;

import com.taskflow.api.dto.AuthResponseDTO;
import com.taskflow.api.dto.ErrorResponseDTO;
import com.taskflow.api.dto.LoginRequestDTO;
import com.taskflow.api.dto.RegisterRequestDTO;
import com.taskflow.api.service.AuthService;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Endpoints para registro, inicio de sesión y emisión de tokens JWT con rol (ADMIN, USER, DEV)")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(
            summary = "Registrar usuario",
            description = "Registra un nuevo usuario con nombre, correo, usuario, contraseña y rol opcional (ADMIN, USER o DEV; por defecto USER), retornando su token JWT con el rol incluido en el subject (username:ROL)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Usuario registrado correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqdWFucGVyZXo6REVWIiwicm9sZSI6IkRFViJ9.signature",
                                      "tokenType": "Bearer",
                                      "username": "juanperez",
                                      "name": "Juan Pérez",
                                      "email": "juan.perez@example.com",
                                      "role": "DEV",
                                      "expiresIn": 28800000
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos de registro inválidos",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 400,
                                      "error": "Error de Validación",
                                      "message": "Uno o más campos enviados en la solicitud contienen valores inválidos.",
                                      "path": "/api/v1/auth/register",
                                      "timestamp": "2026-12-03T18:30:00",
                                      "validationErrors": {
                                        "email": "El correo electrónico no tiene un formato válido",
                                        "role": "El rol debe ser ADMIN, USER o DEV"
                                      }
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "El nombre de usuario o correo ya se encuentra registrado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 409,
                                      "error": "Conflicto de Recurso",
                                      "message": "Ya existe un usuario registrado con el username: juanperez",
                                      "path": "/api/v1/auth/register",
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
                                      "path": "/api/v1/auth/register",
                                      "timestamp": "2026-12-03T18:30:00"
                                    }
                                    """)
                    )
            )
    })
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody RegisterRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(requestDTO));
    }

    @PostMapping("/login")
    @Operation(
            summary = "Iniciar sesión",
            description = "Autentica al usuario con credenciales y emite un Token JWT con el formato username:ROL (ADMIN, USER o DEV) en el campo subject."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Autenticación exitosa",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbjpBRE1JTiIsInJvbGUiOiJBRE1JTiJ9.signature",
                                      "tokenType": "Bearer",
                                      "username": "admin",
                                      "name": "Administrador",
                                      "email": "admin@taskflow.api",
                                      "role": "ADMIN",
                                      "expiresIn": 28800000
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos de acceso inválidos",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 400,
                                      "error": "Error de Validación",
                                      "message": "Uno o más campos enviados en la solicitud contienen valores inválidos.",
                                      "path": "/api/v1/auth/login",
                                      "timestamp": "2026-12-03T18:30:00",
                                      "validationErrors": {
                                        "password": "La contraseña es obligatoria"
                                      }
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Credenciales inválidas",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 401,
                                      "error": "Credenciales Inválidas",
                                      "message": "Usuario o contraseña incorrectos.",
                                      "path": "/api/v1/auth/login",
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
                                      "path": "/api/v1/auth/login",
                                      "timestamp": "2026-12-03T18:30:00"
                                    }
                                    """)
                    )
            )
    })
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO requestDTO) {
        return ResponseEntity.ok(authService.login(requestDTO));
    }
}
