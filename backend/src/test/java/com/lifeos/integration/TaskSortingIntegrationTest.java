package com.lifeos.integration;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.lifeos.LifeOsApplication;
import com.lifeos.infrastructure.persistence.TaskJpaRepository;
import org.junit.jupiter.api.BeforeEach;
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
class TaskSortingIntegrationTest {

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

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskJpaRepository taskJpaRepository;

    @BeforeEach
    void cleanTasks() {
        taskJpaRepository.deleteAll();
    }

    @Test
    void pendingTasksOrderedByPriorityThenDueDate() throws Exception {
        createTask("Sem prazo", "medium", null);
        createTask("Prazo tarde", "medium", "2026-06-30");
        createTask("Prazo cedo", "medium", "2026-06-05");
        createTask("Alta prioridade", "high", "2026-06-30");

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(4)))
                .andExpect(jsonPath("$.items[0].title", is("Alta prioridade")))
                .andExpect(jsonPath("$.items[1].title", is("Prazo cedo")))
                .andExpect(jsonPath("$.items[2].title", is("Prazo tarde")))
                .andExpect(jsonPath("$.items[3].title", is("Sem prazo")));
    }

    @Test
    void reorderAfterDueDateUpdate() throws Exception {
        String earlyId = createTaskAndReturnId("Prazo cedo", "medium", "2026-06-05");
        createTask("Prazo tarde", "medium", "2026-06-30");

        mockMvc.perform(get("/tasks"))
                .andExpect(jsonPath("$.items[0].title", is("Prazo cedo")))
                .andExpect(jsonPath("$.items[1].title", is("Prazo tarde")));

        mockMvc.perform(patch("/tasks/{id}", earlyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"due_date\":\"2026-07-15\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/tasks"))
                .andExpect(jsonPath("$.items[0].title", is("Prazo tarde")))
                .andExpect(jsonPath("$.items[1].title", is("Prazo cedo")));
    }

    private void createTask(String title, String priority, String dueDate) throws Exception {
        String body = dueDate == null
                ? String.format("{\"title\":\"%s\",\"priority\":\"%s\"}", title, priority)
                : String.format(
                        "{\"title\":\"%s\",\"priority\":\"%s\",\"due_date\":\"%s\"}", title, priority, dueDate);
        mockMvc.perform(post("/tasks").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
    }

    private String createTaskAndReturnId(String title, String priority, String dueDate) throws Exception {
        String body = String.format(
                "{\"title\":\"%s\",\"priority\":\"%s\",\"due_date\":\"%s\"}", title, priority, dueDate);
        MvcResult result = mockMvc.perform(post("/tasks").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
    }
}
