package com.lifeos.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lifeos.LifeOsApplication;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.domain.Priority;
import com.lifeos.domain.Task;
import com.lifeos.domain.TaskStatus;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** SC-003: listagem com 10k tarefas pendentes em tempo aceitável (≤ 5 s). */
@SpringBootTest(classes = LifeOsApplication.class)
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
@Tag("performance")
class TaskPerformanceIntegrationTest {

    private static final int TASK_COUNT = 10_000;
    private static final long MAX_LIST_MS = 5_000;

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
    private TaskRepository taskRepository;

    @Test
    void listPendingTasksWith10kRecordsWithinFiveSeconds() throws Exception {
        Instant now = Instant.now();
        for (int i = 0; i < TASK_COUNT; i++) {
            Priority priority = Priority.values()[i % Priority.values().length];
            taskRepository.save(new Task(
                    UUID.randomUUID(),
                    "Perf " + i,
                    null,
                    priority,
                    null,
                    TaskStatus.PENDING,
                    null,
                    now.plusSeconds(i),
                    now,
                    null));
        }

        long start = System.nanoTime();
        mockMvc.perform(get("/tasks").param("limit", "50")).andExpect(status().isOk());
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        assertThat(elapsedMs)
                .as("GET /tasks com %d registros deve responder em até %d ms", TASK_COUNT, MAX_LIST_MS)
                .isLessThan(MAX_LIST_MS);
    }
}
