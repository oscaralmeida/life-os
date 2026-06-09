package com.lifeos.integration;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.lifeos.LifeOsApplication;
import com.lifeos.infrastructure.persistence.GoalJpaRepository;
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
class GoalApiIntegrationTest {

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

    @Autowired
    private GoalJpaRepository goalJpaRepository;

    @BeforeEach
    void cleanDatabase() {
        taskJpaRepository.deleteAll();
        goalJpaRepository.deleteAll();
    }

    @Test
    void createLinkSwitchAndDeleteGoal() throws Exception {
        String goalAId = createGoal("Meta A");
        String goalBId = createGoal("Meta B");
        String task1Id = createTask("Tarefa 1");
        String task2Id = createTask("Tarefa 2");

        mockMvc.perform(put("/tasks/{id}/goal", task1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"goal_id\":\"" + goalAId + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.goal_id", is(goalAId)));

        mockMvc.perform(put("/tasks/{id}/goal", task2Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"goal_id\":\"" + goalAId + "\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/goals/{id}/tasks", goalAId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(2)));

        mockMvc.perform(get("/goals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].task_count", is(2)));

        mockMvc.perform(put("/tasks/{id}/goal", task1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"goal_id\":\"" + goalBId + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.goal_id", is(goalBId)));

        mockMvc.perform(get("/goals/{id}/tasks", goalAId))
                .andExpect(jsonPath("$.items", hasSize(1)));

        mockMvc.perform(get("/goals/{id}/tasks", goalBId))
                .andExpect(jsonPath("$.items", hasSize(1)));

        mockMvc.perform(delete("/goals/{id}", goalAId)).andExpect(status().isNoContent());

        mockMvc.perform(get("/tasks/{id}", task2Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.goal_id", nullValue()));

        mockMvc.perform(get("/tasks"))
                .andExpect(jsonPath("$.items", hasSize(2)));
    }

    @Test
    void unlinkTaskFromGoal() throws Exception {
        String goalId = createGoal("Meta");
        String taskId = createTask("Tarefa");

        mockMvc.perform(put("/tasks/{id}/goal", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"goal_id\":\"" + goalId + "\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/tasks/{id}/goal", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.goal_id").isEmpty());

        mockMvc.perform(get("/goals/{id}", goalId))
                .andExpect(jsonPath("$.task_count", is(0)));
    }

    @Test
    void updateGoal() throws Exception {
        String goalId = createGoal("Meta original");

        mockMvc.perform(patch("/goals/{id}", goalId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Meta atualizada\",\"description\":\"Detalhe\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Meta atualizada")));
    }

    private String createGoal(String title) throws Exception {
        MvcResult result = mockMvc.perform(post("/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + title + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
    }

    private String createTask(String title) throws Exception {
        MvcResult result = mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + title + "\",\"priority\":\"medium\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
    }
}
