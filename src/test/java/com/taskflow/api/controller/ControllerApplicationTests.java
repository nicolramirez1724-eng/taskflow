package com.taskflow.api.controller;

import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
@WithMockUser(username = "tester", roles = "ADMIN")
class ControllerApplicationTests {

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private EntityManager entityManager;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(context)
				.apply(springSecurity())
				.build();
	}

	@Test
	void contextLoads() {
	}

	@Test
	void categoriesSeededFromDataSql() {
		Long count = entityManager
				.createQuery("SELECT COUNT(c) FROM Category c", Long.class)
				.getSingleResult();
		assertThat(count).isGreaterThanOrEqualTo(3L);
	}

	@Test
	void healthEndpointReturnsUp() throws Exception {
		mockMvc.perform(get("/api/v1/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"));
	}

	@Test
	void tasksCrudFilterAndStatsWork() throws Exception {
		MvcResult initialStats = mockMvc.perform(get("/api/v1/stats"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.environment").value("Desarrollo Local (MySQL)"))
				.andReturn();

		String statsJson = initialStats.getResponse().getContentAsString();
		int baselineTotal = ((Number) JsonPath.read(statsJson, "$.totalTasks")).intValue();
		int baselineCompleted = ((Number) JsonPath.read(statsJson, "$.completedTasks")).intValue();
		int baselinePending = ((Number) JsonPath.read(statsJson, "$.pendingTasks")).intValue();

		MvcResult firstTaskResult = mockMvc.perform(post("/api/v1/tasks")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\":\"Diseñar DTOs REST\",\"description\":\"Implementar Java Records y ResponseEntity en TaskFlow API\"}"))
				.andExpect(status().isCreated())
				.andExpect(header().doesNotExist("Location"))
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.title").value("Diseñar DTOs REST"))
				.andExpect(jsonPath("$.completed").value(false))
				.andReturn();

		long firstTaskId = ((Number) JsonPath.read(firstTaskResult.getResponse().getContentAsString(), "$.id")).longValue();

		mockMvc.perform(post("/api/v1/tasks")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\":\"Probar consultas derivadas\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.title").value("Probar consultas derivadas"));

		mockMvc.perform(get("/api/v1/stats"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalTasks").value(baselineTotal + 2))
				.andExpect(jsonPath("$.completedTasks").value(baselineCompleted))
				.andExpect(jsonPath("$.pendingTasks").value(baselinePending + 2));

		mockMvc.perform(put("/api/v1/tasks/{id}", firstTaskId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\":\"Diseñar DTOs REST v2\",\"description\":\"Actualizada con PUT\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Diseñar DTOs REST v2"))
				.andExpect(jsonPath("$.description").value("Actualizada con PUT"));

		mockMvc.perform(patch("/api/v1/tasks/{id}/complete", firstTaskId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.completed").value(true));

		mockMvc.perform(get("/api/v1/stats"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalTasks").value(baselineTotal + 2))
				.andExpect(jsonPath("$.completedTasks").value(baselineCompleted + 1))
				.andExpect(jsonPath("$.pendingTasks").value(baselinePending + 1));

		mockMvc.perform(get("/api/v1/tasks").param("completed", "true"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].title", hasItem("Diseñar DTOs REST v2")));

		mockMvc.perform(get("/api/v1/tasks").param("search", "derivadas"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()", greaterThanOrEqualTo(1)))
				.andExpect(jsonPath("$[*].title", hasItem("Probar consultas derivadas")));

		mockMvc.perform(get("/api/v1/tasks/{id}", firstTaskId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Diseñar DTOs REST v2"));

		mockMvc.perform(delete("/api/v1/tasks/{id}", firstTaskId))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/v1/tasks/{id}", firstTaskId))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.error").value("Recurso No Encontrado"))
				.andExpect(jsonPath("$.path").value("/api/v1/tasks/" + firstTaskId))
				.andExpect(jsonPath("$.message").exists());
	}

	@Test
	void createAndUpdateTaskWithInvalidDataReturn400WithErrorResponse() throws Exception {
		mockMvc.perform(post("/api/v1/tasks")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\":\"\",\"description\":\"Título vacío\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.error").value("Error de Validación"))
				.andExpect(jsonPath("$.message").value("Uno o más campos enviados en la solicitud contienen valores inválidos."))
				.andExpect(jsonPath("$.path").value("/api/v1/tasks"))
				.andExpect(jsonPath("$.timestamp").exists())
				.andExpect(jsonPath("$.validationErrors.title").exists());

		mockMvc.perform(post("/api/v1/tasks")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"description\":\"Sin título\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.validationErrors.title").value("El título de la tarea no puede estar vacío"));

		mockMvc.perform(post("/api/v1/tasks")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\":\"ab\",\"description\":\"Título corto\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.validationErrors.title").value("El título debe tener entre 3 y 100 caracteres"));

		String description501 = "a".repeat(501);
		mockMvc.perform(post("/api/v1/tasks")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\":\"Título válido\",\"description\":\"" + description501 + "\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.validationErrors.description").value("La descripción no puede superar los 500 caracteres"));

		MvcResult created = mockMvc.perform(post("/api/v1/tasks")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\":\"Tarea válida\",\"description\":\"Desc\"}"))
				.andExpect(status().isCreated())
				.andReturn();
		long id = ((Number) JsonPath.read(created.getResponse().getContentAsString(), "$.id")).longValue();

		mockMvc.perform(put("/api/v1/tasks/{id}", id)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\":\"\",\"description\":\"Actualización inválida\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.path").value("/api/v1/tasks/" + id))
				.andExpect(jsonPath("$.validationErrors.title").exists());
	}

	@Test
	void taskNotFoundReturns404WithErrorResponse() throws Exception {
		mockMvc.perform(get("/api/v1/tasks/999999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.error").value("Recurso No Encontrado"))
				.andExpect(jsonPath("$.message").value("Tarea no encontrada con id: 999999"))
				.andExpect(jsonPath("$.path").value("/api/v1/tasks/999999"))
				.andExpect(jsonPath("$.timestamp").exists())
				.andExpect(jsonPath("$.validationErrors").doesNotExist());

		mockMvc.perform(put("/api/v1/tasks/999999")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\":\"Inexistente\",\"description\":\"Desc\"}"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.path").value("/api/v1/tasks/999999"));

		mockMvc.perform(patch("/api/v1/tasks/999999/complete"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.path").value("/api/v1/tasks/999999/complete"));

		mockMvc.perform(delete("/api/v1/tasks/999999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.path").value("/api/v1/tasks/999999"));
	}
}
