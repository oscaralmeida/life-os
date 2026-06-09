package com.lifeos.contract;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.lifeos.LifeOsApplication;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.parser.OpenAPIV3Parser;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(classes = LifeOsApplication.class)
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
class GoalsContractTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("lifeos")
            .withUsername("lifeos")
            .withPassword("lifeos");

    @DynamicPropertySource
    static void configureDatasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    private static OpenAPI openApi;

    @Autowired
    private MockMvc mockMvc;

    @BeforeAll
    static void loadOpenApiSpec() {
        Path specPath = Path.of("..", "specs", "001-lifeos-tasks-goals", "contracts", "openapi.yaml")
                .toAbsolutePath()
                .normalize();
        openApi = new OpenAPIV3Parser().read(specPath.toString());
        assertThat(openApi).isNotNull();
    }

    @Test
    void openApiDefinesUs3GoalOperations() {
        assertThat(openApi.getPaths()).containsKeys("/goals", "/goals/{goalId}", "/goals/{goalId}/tasks", "/tasks/{taskId}/goal");
        assertThat(openApi.getPaths().get("/goals").readOperationsMap())
                .containsKeys(PathItem.HttpMethod.GET, PathItem.HttpMethod.POST);
        assertThat(openApi.getPaths().get("/tasks/{taskId}/goal").readOperationsMap())
                .containsKeys(PathItem.HttpMethod.PUT, PathItem.HttpMethod.DELETE);
    }

    @Test
    void goalsAndTaskLinkMatchContract() throws Exception {
        MvcResult goalResult = mockMvc.perform(post("/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Contrato meta\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String goalId = JsonPath.read(goalResult.getResponse().getContentAsString(), "$.id");

        MvcResult taskResult = mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Contrato tarefa\",\"priority\":\"low\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String taskId = JsonPath.read(taskResult.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(put("/tasks/{id}/goal", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"goal_id\":\"" + goalId + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.goal_id", is(goalId)));

        mockMvc.perform(get("/goals")).andExpect(status().isOk());
        mockMvc.perform(get("/goals/{id}/tasks", goalId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)));
    }
}
