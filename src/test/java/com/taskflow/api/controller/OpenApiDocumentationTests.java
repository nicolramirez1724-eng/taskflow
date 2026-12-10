package com.taskflow.api.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class OpenApiDocumentationTests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void openApiDocsEndpointExposesDocumentedTagsOperationsAndSchemas() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("TaskFlow API"))
                .andExpect(jsonPath("$.info.version").value("v1"))
                .andExpect(jsonPath("$.info.description", containsString("username:ROL")))
                .andExpect(jsonPath("$.info.description", containsString("Matriz de permisos")))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.description", containsString("ADMIN, USER o DEV")))
                .andExpect(jsonPath("$.tags[*].name", hasItem("Autenticación")))
                .andExpect(jsonPath("$.tags[*].name", hasItem("Categories")))
                .andExpect(jsonPath("$.tags[*].name", hasItem("Tasks")))
                .andExpect(jsonPath("$.tags[*].name", hasItem("Stats")))
                .andExpect(jsonPath("$.tags[*].name", hasItem("Health")))
                .andExpect(jsonPath("$.paths['/api/auth/register']").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/auth/login']").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/v1/auth/register'].post.summary").value("Registrar usuario"))
                .andExpect(jsonPath("$.paths['/api/v1/auth/register'].post.responses['201'].content['application/json'].schema['$ref']").value("#/components/schemas/AuthResponseDTO"))
                .andExpect(jsonPath("$.paths['/api/v1/auth/login'].post.summary").value("Iniciar sesión"))
                .andExpect(jsonPath("$.paths['/api/v1/auth/login'].post.responses['200'].content['application/json'].schema['$ref']").value("#/components/schemas/AuthResponseDTO"))
                .andExpect(jsonPath("$.paths['/api/v1/auth/login'].post.responses['401'].content['application/json'].schema['$ref']").value("#/components/schemas/ErrorResponseDTO"))
                .andExpect(jsonPath("$.paths['/api/v1/categories'].get.summary").value("Listar categorías"))
                .andExpect(jsonPath("$.paths['/api/v1/categories'].get.responses['401'].content['application/json'].schema['$ref']").value("#/components/schemas/ErrorResponseDTO"))
                .andExpect(jsonPath("$.paths['/api/v1/categories'].post.responses['400'].content['application/json'].schema['$ref']").value("#/components/schemas/ErrorResponseDTO"))
                .andExpect(jsonPath("$.paths['/api/v1/categories'].post.responses['403'].content['application/json'].schema['$ref']").value("#/components/schemas/ErrorResponseDTO"))
                .andExpect(jsonPath("$.paths['/api/v1/categories'].post.responses['409'].content['application/json'].schema['$ref']").value("#/components/schemas/ErrorResponseDTO"))
                .andExpect(jsonPath("$.paths['/api/v1/categories'].post.responses['500'].content['application/json'].schema['$ref']").value("#/components/schemas/ErrorResponseDTO"))
                .andExpect(jsonPath("$.paths['/api/v1/tasks'].get.summary").value("Listar tareas"))
                .andExpect(jsonPath("$.paths['/api/v1/tasks'].get.responses['403'].content['application/json'].schema['$ref']").value("#/components/schemas/ErrorResponseDTO"))
                .andExpect(jsonPath("$.paths['/api/v1/tasks'].post.responses['400'].content['application/json'].schema['$ref']").value("#/components/schemas/ErrorResponseDTO"))
                .andExpect(jsonPath("$.paths['/api/v1/tasks/{id}'].get.responses['404'].content['application/json'].schema['$ref']").value("#/components/schemas/ErrorResponseDTO"))
                .andExpect(jsonPath("$.paths['/api/v1/tasks/{id}'].delete.responses['403'].content['application/json'].schema['$ref']").value("#/components/schemas/ErrorResponseDTO"))
                .andExpect(jsonPath("$.paths['/api/v1/stats'].get.summary").value("Obtener estadísticas"))
                .andExpect(jsonPath("$.paths['/api/v1/stats'].get.responses['403'].content['application/json'].schema['$ref']").value("#/components/schemas/ErrorResponseDTO"))
                .andExpect(jsonPath("$.paths['/api/v1/stats'].get.responses['500'].content['application/json'].schema['$ref']").value("#/components/schemas/ErrorResponseDTO"))
                .andExpect(jsonPath("$.paths['/api/v1/health'].get.summary").value("Verificar estado del servicio"))
                .andExpect(jsonPath("$.components.schemas.RegisterRequestDTO.description").exists())
                .andExpect(jsonPath("$.components.schemas.RegisterRequestDTO.properties.role.enum", hasItems("ADMIN", "USER", "DEV")))
                .andExpect(jsonPath("$.components.schemas.LoginRequestDTO.description").exists())
                .andExpect(jsonPath("$.components.schemas.AuthResponseDTO.description").exists())
                .andExpect(jsonPath("$.components.schemas.AuthResponseDTO.properties.role.enum", hasItems("ADMIN", "USER", "DEV")))
                .andExpect(jsonPath("$.components.schemas.CategoryRequestDTO.description").exists())
                .andExpect(jsonPath("$.components.schemas.CategoryResponseDTO.description").exists())
                .andExpect(jsonPath("$.components.schemas.TaskRequestDTO.description").exists())
                .andExpect(jsonPath("$.components.schemas.TaskResponseDTO.description").exists())
                .andExpect(jsonPath("$.components.schemas.TaskStatsResponse.description").exists())
                .andExpect(jsonPath("$.components.schemas.ErrorResponseDTO.description").exists())
                .andExpect(jsonPath("$.components.schemas.ErrorResponseDTO.properties.validationErrors").exists());
    }

    @Test
    void swaggerUiEndpointIsAccessible() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }
}
