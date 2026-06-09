package com.lifeos.contract;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lifeos.domain.Priority;
import com.lifeos.domain.Task;
import com.lifeos.domain.TaskSortOrder;
import com.lifeos.domain.TaskStatus;
import java.io.InputStream;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Paridade FR-003a: mesma ordem que fixtures compartilhadas com o frontend. */
class TaskSortParityTest {

    private static final ObjectMapper MAPPER = new ObjectMapper().findAndRegisterModules();

    @Test
    void sortMatchesSharedFixture() throws Exception {
        List<Task> unsorted = loadTasks("/sort-parity/tasks-unsorted.json");
        List<String> expectedIds = loadExpectedIds("/sort-parity/expected-order.json");

        List<Task> sorted = new ArrayList<>(unsorted);
        sorted.sort(TaskSortOrder::compare);

        assertThat(sorted.stream().map(t -> t.id().toString()).toList()).isEqualTo(expectedIds);
    }

    private static List<Task> loadTasks(String resource) throws Exception {
        try (InputStream in = TaskSortParityTest.class.getResourceAsStream(resource)) {
            List<JsonNode> nodes = MAPPER.readValue(in, new TypeReference<>() {});
            List<Task> tasks = new ArrayList<>();
            for (JsonNode node : nodes) {
                tasks.add(new Task(
                        UUID.fromString(node.get("id").asText()),
                        node.get("title").asText(),
                        null,
                        Priority.valueOf(node.get("priority").asText().toUpperCase()),
                        node.hasNonNull("due_date")
                                ? LocalDate.parse(node.get("due_date").asText())
                                : null,
                        TaskStatus.valueOf(node.get("status").asText().toUpperCase()),
                        null,
                        Instant.parse(node.get("created_at").asText()),
                        Instant.parse(node.get("updated_at").asText()),
                        null));
            }
            return tasks;
        }
    }

    private static List<String> loadExpectedIds(String resource) throws Exception {
        try (InputStream in = TaskSortParityTest.class.getResourceAsStream(resource)) {
            return MAPPER.readValue(in, new TypeReference<>() {});
        }
    }
}
