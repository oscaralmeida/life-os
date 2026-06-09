package com.lifeos.contract;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(classes = LifeOsApplication.class)
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
class TasksContractTest {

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
        assertThat(openApi.getPaths()).isNotNull();
    }

    @Test
    void openApiDefinesUs1TaskOperations() {
        assertThat(openApi.getPaths()).containsKeys("/tasks", "/tasks/{taskId}/complete");
        assertThat(openApi.getPaths().get("/tasks").readOperationsMap())
                .containsKeys(PathItem.HttpMethod.GET, PathItem.HttpMethod.POST);
        assertThat(openApi.getPaths().get("/tasks/{taskId}/complete").readOperationsMap())
                .containsKey(PathItem.HttpMethod.PATCH);
    }

    @Test
    void postAndGetTasksMatchContractPaths() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Contrato\",\"priority\":\"low\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/tasks")).andExpect(status().isOk());
    }
}
