package com.taskflow.api.controller;

import com.jayway.jsonpath.JsonPath;
import com.taskflow.api.model.User;
import com.taskflow.api.repository.UserRepository;
import com.taskflow.api.security.JwtProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class AuthControllerTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtProvider jwtProvider;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    private String uniqueSuffix() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    @Test
    void defaultAdminCanLoginOnV1AuthAndHasFullAccessAcrossEndpoints() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "admin",
                                  "password": "admin123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andReturn();

        String token = JsonPath.read(loginResult.getResponse().getContentAsString(), "$.token");
        assertThat(jwtProvider.getSubjectFromToken(token)).isEqualTo("admin:ADMIN");
        assertThat(jwtProvider.getUsernameFromToken(token)).isEqualTo("admin");
        assertThat(jwtProvider.getRoleFromToken(token)).isEqualTo("ADMIN");

        mockMvc.perform(get("/api/v1/tasks")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/stats")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());

        MvcResult createdTask = mockMvc.perform(post("/api/v1/tasks")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Tarea Admin\",\"description\":\"Control total\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long taskId = ((Number) JsonPath.read(createdTask.getResponse().getContentAsString(), "$.id")).longValue();

        mockMvc.perform(delete("/api/v1/tasks/{id}", taskId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNoContent());

        String categoryName = "Infraestructura-" + uniqueSuffix();
        MvcResult createdCategory = mockMvc.perform(post("/api/v1/categories")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + categoryName + "\",\"description\":\"Categoría admin\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long categoryId = ((Number) JsonPath.read(createdCategory.getResponse().getContentAsString(), "$.id")).longValue();

        mockMvc.perform(put("/api/v1/categories/{id}", categoryId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + categoryName + "-Cloud\",\"description\":\"Actualizada\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/v1/categories/{id}", categoryId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    @Test
    void userRoleCanManageSingleTasksAndReadCategoriesButCannotListTasksStatsDeleteOrMutateCategories() throws Exception {
        String suffix = uniqueSuffix();
        String username = "anauser_" + suffix;
        String email = "ana." + suffix + "@example.com";

        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ana Gómez",
                                  "email": "%s",
                                  "username": "%s",
                                  "password": "Password123"
                                }
                                """.formatted(email.toUpperCase(), username)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.name").value("Ana Gómez"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.expiresIn").isNumber())
                .andReturn();

        User saved = userRepository.findByUsernameIgnoreCase(username).orElseThrow();
        assertThat(saved.getPassword()).isNotEqualTo("Password123");
        assertThat(passwordEncoder.matches("Password123", saved.getPassword())).isTrue();
        assertThat(saved.getRole()).isEqualTo("USER");

        String token = JsonPath.read(result.getResponse().getContentAsString(), "$.token");
        assertThat(jwtProvider.getSubjectFromToken(token)).isEqualTo(username + ":USER");
        assertThat(jwtProvider.getUsernameFromToken(token)).isEqualTo(username);
        assertThat(jwtProvider.getRoleFromToken(token)).isEqualTo("USER");

        // USER no puede listar tareas ni consultar estadísticas
        mockMvc.perform(get("/api/v1/tasks")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Acceso Denegado"))
                .andExpect(jsonPath("$.path").value("/api/v1/tasks"));

        mockMvc.perform(get("/api/v1/stats")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Acceso Denegado"))
                .andExpect(jsonPath("$.path").value("/api/v1/stats"));

        // USER sí puede crear, ver por ID, actualizar y completar tareas
        MvcResult createdTask = mockMvc.perform(post("/api/v1/tasks")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Tarea de usuario\",\"description\":\"Permitida para USER\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long taskId = ((Number) JsonPath.read(createdTask.getResponse().getContentAsString(), "$.id")).longValue();

        mockMvc.perform(get("/api/v1/tasks/{id}", taskId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/v1/tasks/{id}", taskId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Tarea actualizada\",\"description\":\"Por USER\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/tasks/{id}/complete", taskId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());

        // USER no puede eliminar tareas
        mockMvc.perform(delete("/api/v1/tasks/{id}", taskId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Acceso Denegado"));

        // USER puede leer categorías, pero no crear/editar/eliminar categorías
        mockMvc.perform(get("/api/v1/categories")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/categories")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Restringida\",\"description\":\"No permitida para USER\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Acceso Denegado"));
    }

    @Test
    void devRoleCanListTasksAndStatsButCannotDeleteTasksOrMutateCategories() throws Exception {
        String suffix = uniqueSuffix();
        String devUsername = "luisdev_" + suffix;
        String devEmail = "luis." + suffix + "@example.com";

        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Luis Dev",
                                  "email": "%s",
                                  "username": "%s",
                                  "password": "Password123",
                                  "role": "dev"
                                }
                                """.formatted(devEmail, devUsername)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value(devUsername))
                .andExpect(jsonPath("$.role").value("DEV"))
                .andReturn();

        String token = JsonPath.read(result.getResponse().getContentAsString(), "$.token");
        assertThat(jwtProvider.getSubjectFromToken(token)).isEqualTo(devUsername + ":DEV");
        assertThat(jwtProvider.getUsernameFromToken(token)).isEqualTo(devUsername);
        assertThat(jwtProvider.getRoleFromToken(token)).isEqualTo("DEV");

        mockMvc.perform(get("/api/v1/tasks")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/stats")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/categories")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());

        MvcResult createdTask = mockMvc.perform(post("/api/v1/tasks")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Tarea Dev\",\"description\":\"Creada por DEV\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long taskId = ((Number) JsonPath.read(createdTask.getResponse().getContentAsString(), "$.id")).longValue();

        // DEV no puede eliminar tareas ni crear categorías
        mockMvc.perform(delete("/api/v1/tasks/{id}", taskId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Acceso Denegado"));

        mockMvc.perform(post("/api/v1/categories")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"DevOps\",\"description\":\"Solo ADMIN\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Acceso Denegado"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Invitado",
                                  "email": "guest_%s@example.com",
                                  "username": "guest_%s",
                                  "password": "Password123",
                                  "role": "GUEST"
                                }
                                """.formatted(suffix, suffix)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Error de Validación"))
                .andExpect(jsonPath("$.validationErrors.role").value("El rol debe ser ADMIN, USER o DEV"));
    }

    @Test
    void registerRejectsDuplicateUsernameAndEmailWith409() throws Exception {
        String suffix = uniqueSuffix();
        String existingUsername = "usuario1_" + suffix;
        String existingEmail = "existente_" + suffix + "@example.com";

        userRepository.save(new User(
                "Usuario Existente",
                existingEmail,
                existingUsername,
                passwordEncoder.encode("Secret123")
        ));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Otro Nombre",
                                  "email": "nuevo_%s@example.com",
                                  "username": "%s",
                                  "password": "Secret123"
                                }
                                """.formatted(suffix, existingUsername.toUpperCase())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflicto de Recurso"))
                .andExpect(jsonPath("$.path").value("/api/v1/auth/register"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Otro Nombre",
                                  "email": "%s",
                                  "username": "usuario2_%s",
                                  "password": "Secret123"
                                }
                                """.formatted(existingEmail.toUpperCase(), suffix)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflicto de Recurso"))
                .andExpect(jsonPath("$.path").value("/api/v1/auth/register"));
    }

    @Test
    void registerRejectsInvalidFieldsWith400() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "correo-invalido",
                                  "username": "ab",
                                  "password": "123"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Error de Validación"))
                .andExpect(jsonPath("$.path").value("/api/v1/auth/register"))
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.validationErrors.username").exists())
                .andExpect(jsonPath("$.validationErrors.password").exists());
    }

    @Test
    void loginAuthenticatesExistingUserAndRejectsWrongCredentials() throws Exception {
        String suffix = uniqueSuffix();
        String username = "carlosr_" + suffix;
        String email = "carlos_" + suffix + "@example.com";

        userRepository.save(new User(
                "Carlos Ruiz",
                email,
                username,
                passwordEncoder.encode("ClaveSegura1")
        ));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "ClaveSegura1"
                                }
                                """.formatted(username)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.name").value("Carlos Ruiz"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("USER"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "ClaveIncorrecta"
                                }
                                """.formatted(username)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Credenciales Inválidas"))
                .andExpect(jsonPath("$.message").value("Usuario o contraseña incorrectos."))
                .andExpect(jsonPath("$.path").value("/api/v1/auth/login"));
    }

    @Test
    void protectedEndpointsRejectMissingOrInvalidJwtWith401WhilePublicRemainOpen() throws Exception {
        mockMvc.perform(get("/api/v1/tasks"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("No Autorizado"))
                .andExpect(jsonPath("$.path").value("/api/v1/tasks"));

        mockMvc.perform(get("/api/v1/categories")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token.invalido.firmado"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.path").value("/api/v1/categories"));

        mockMvc.perform(get("/api/v1/stats"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }
}
