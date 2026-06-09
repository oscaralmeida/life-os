package com.lifeos.contract;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class TaskUpdateContractTest {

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
    void openApiDefinesUs2TaskOperations() {
        assertThat(openApi.getPaths()).containsKeys("/tasks/{taskId}", "/tasks/completed", "/tasks/{taskId}/uncomplete");
        assertThat(openApi.getPaths().get("/tasks/{taskId}").readOperationsMap())
                .containsKeys(PathItem.HttpMethod.PATCH, PathItem.HttpMethod.GET);
        assertThat(openApi.getPaths().get("/tasks/completed").readOperationsMap())
                .containsKey(PathItem.HttpMethod.GET);
        assertThat(openApi.getPaths().get("/tasks/{taskId}/uncomplete").readOperationsMap())
                .containsKey(PathItem.HttpMethod.PATCH);
    }

    @Test
    void patchUpdateAndListCompletedMatchContract() throws Exception {
        MvcResult created = mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Editável\",\"priority\":\"low\",\"due_date\":\"2026-06-01\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        String taskId = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(patch("/tasks/{id}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                "{\"title\":\"Atualizada\",\"description\":\"Nova\",\"priority\":\"high\",\"due_date\":\"2026-06-15\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Atualizada")))
                .andExpect(jsonPath("$.priority", is("high")))
                .andExpect(jsonPath("$.due_date", is("2026-06-15")));

        mockMvc.perform(patch("/tasks/{id}/complete", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("completed")));

        mockMvc.perform(get("/tasks/completed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].title", is("Atualizada")))
                .andExpect(jsonPath("$.items[0].status", is("completed")));

        mockMvc.perform(patch("/tasks/{id}/uncomplete", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("pending")))
                .andExpect(jsonPath("$.completed_at").isEmpty());
    }
}
