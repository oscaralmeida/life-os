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
class TagsSubtasksContractTest {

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
    void openApiDefinesUs4Operations() {
        assertThat(openApi.getPaths()).containsKeys("/tags", "/tasks/{taskId}/tags", "/tasks/{taskId}/subtasks", "/subtasks/{subtaskId}");
        assertThat(openApi.getPaths().get("/tags").readOperationsMap())
                .containsKeys(PathItem.HttpMethod.GET, PathItem.HttpMethod.POST);
    }

    @Test
    void tagsAndSubtasksMatchContract() throws Exception {
        MvcResult tagResult = mockMvc.perform(post("/tags")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"urgente\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String tagId = JsonPath.read(tagResult.getResponse().getContentAsString(), "$.id");

        MvcResult taskResult = mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Com tags\",\"priority\":\"medium\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String taskId = JsonPath.read(taskResult.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(put("/tasks/{id}/tags", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tag_ids\":[\"" + tagId + "\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tags", hasSize(1)))
                .andExpect(jsonPath("$.tags[0].name", is("urgente")));

        mockMvc.perform(get("/tags")).andExpect(status().isOk());

        mockMvc.perform(post("/tasks/{id}/subtasks", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Passo 1\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/tasks/{id}/subtasks", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)));
    }
}
