package com.lifeos.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.lifeos.application.TaskEnricher;
import com.lifeos.application.dto.TaskDto.ApiPriority;
import com.lifeos.application.dto.TaskDto.ApiTaskStatus;
import com.lifeos.application.dto.TaskDto.SubtaskSummaryResponse;
import com.lifeos.application.dto.TaskDto.TaskResponse;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.application.usecases.UpdateTaskUseCase;
import com.lifeos.domain.NotFoundException;
import com.lifeos.domain.Priority;
import com.lifeos.domain.Task;
import com.lifeos.domain.TaskStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UpdateTaskUseCaseTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskEnricher taskEnricher;

    private UpdateTaskUseCase useCase;
    private ObjectMapper objectMapper;
    private UUID taskId;
    private Task existing;

    @BeforeEach
    void setUp() {
        useCase = new UpdateTaskUseCase(taskRepository, taskEnricher);
        objectMapper = new ObjectMapper();
        lenient()
                .when(taskEnricher.toResponse(any(Task.class)))
                .thenAnswer(invocation -> {
                    Task t = invocation.getArgument(0);
                    return new TaskResponse(
                            t.id(),
                            t.title(),
                            t.description(),
                            ApiPriority.fromDomain(t.priority()),
                            t.dueDate(),
                            ApiTaskStatus.fromDomain(t.status()),
                            t.goalId(),
                            java.util.List.of(),
                            new SubtaskSummaryResponse(0, 0),
                            t.createdAt(),
                            t.updatedAt(),
                            t.completedAt());
                });
        taskId = UUID.randomUUID();
        existing = new Task(
                taskId,
                "Título original",
                "Descrição original",
                Priority.MEDIUM,
                LocalDate.of(2026, 6, 10),
                TaskStatus.PENDING,
                null,
                Instant.parse("2026-06-01T10:00:00Z"),
                Instant.parse("2026-06-01T10:00:00Z"),
                null);
    }

    @Test
    void updatesEditableFields() throws Exception {
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(existing));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ObjectNode patch = objectMapper.createObjectNode();
        patch.put("title", "  Novo título  ");
        patch.put("description", "Nova descrição");
        patch.put("priority", "high");
        patch.put("due_date", "2026-06-20");

        TaskResponse response = useCase.execute(taskId, patch);

        assertThat(response.title()).isEqualTo("Novo título");
        assertThat(response.priority()).isEqualTo(ApiPriority.HIGH);
        assertThat(response.dueDate()).isEqualTo(LocalDate.of(2026, 6, 20));

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(captor.capture());
        Task saved = captor.getValue();
        assertThat(saved.title()).isEqualTo("Novo título");
        assertThat(saved.priority()).isEqualTo(Priority.HIGH);
        assertThat(saved.dueDate()).isEqualTo(LocalDate.of(2026, 6, 20));
        assertThat(saved.status()).isEqualTo(TaskStatus.PENDING);
    }

    @Test
    void clearsDueDateWhenExplicitNull() throws Exception {
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(existing));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ObjectNode patch = objectMapper.createObjectNode();
        patch.putNull("due_date");

        TaskResponse response = useCase.execute(taskId, patch);

        assertThat(response.dueDate()).isNull();
    }

    @Test
    void rejectsBlankTitleWhenProvided() throws Exception {
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(existing));

        ObjectNode patch = objectMapper.createObjectNode();
        patch.put("title", "   ");

        assertThatThrownBy(() -> useCase.execute(taskId, patch))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Título é obrigatório");
    }

    @Test
    void throwsWhenTaskNotFound() {
        when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

        ObjectNode patch = objectMapper.createObjectNode();
        patch.put("title", "Qualquer");

        assertThatThrownBy(() -> useCase.execute(taskId, patch))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Tarefa não encontrada");
    }
}
