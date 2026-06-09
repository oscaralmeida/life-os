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
class SubtaskApiIntegrationTest {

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

    @Test
    void subtasksDoNotAppearInPendingListButAppearInTaskDetail() throws Exception {
        MvcResult taskResult = mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Principal\",\"priority\":\"high\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String taskId = JsonPath.read(taskResult.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post("/tasks/{id}/subtasks", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Sub 1\"}"))
                .andExpect(status().isCreated());

        MvcResult subResult = mockMvc.perform(post("/tasks/{id}/subtasks", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Sub 2\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String subtaskId = JsonPath.read(subResult.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(patch("/subtasks/{id}", subtaskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"completed\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].title", is("Principal")))
                .andExpect(jsonPath("$.items[0].subtask_summary.total", is(2)))
                .andExpect(jsonPath("$.items[0].subtask_summary.completed", is(1)));

        mockMvc.perform(get("/tasks/{id}", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subtasks", hasSize(2)))
                .andExpect(jsonPath("$.subtasks[1].status", is("completed")));
    }
}
