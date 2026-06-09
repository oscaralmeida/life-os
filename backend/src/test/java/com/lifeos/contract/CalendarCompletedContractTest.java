package com.lifeos.contract;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lifeos.LifeOsApplication;
import java.nio.file.Files;
import java.nio.file.Path;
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
class CalendarCompletedContractTest {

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
    void openApiDefinesDueDateFiltersOnCompletedTasks() throws Exception {
        Path specPath = Path.of("..", "specs", "001-lifeos-tasks-goals", "contracts", "openapi.yaml")
                .toAbsolutePath()
                .normalize();
        String content = Files.readString(specPath);
        int sectionStart = content.indexOf("/tasks/completed:");
        assertThat(sectionStart).isGreaterThan(0);
        String section = content.substring(sectionStart, Math.min(sectionStart + 600, content.length()));
        assertThat(section).contains("DueBefore");
        assertThat(section).contains("DueAfter");
    }

    @Test
    void getCompletedTasksWithDueDateFiltersReturnsFilteredList() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"title":"Calendário","priority":"high","due_date":"2026-06-08"}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/tasks/completed")
                        .param("due_after", "2026-06-01")
                        .param("due_before", "2026-06-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(0)));
    }
}
