package com.lifeos.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.lifeos.application.dto.TaskDto.ApiPriority;
import com.lifeos.application.dto.TaskDto.TaskCreateRequest;
import com.lifeos.application.dto.TaskDto.TaskResponse;
import com.lifeos.application.TaskEnricher;
import com.lifeos.application.ports.GoalRepository;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.application.usecases.CreateTaskUseCase;
import com.lifeos.domain.Priority;
import com.lifeos.domain.Task;
import com.lifeos.domain.TaskStatus;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CreateTaskUseCaseTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private GoalRepository goalRepository;

    @Mock
    private TaskEnricher taskEnricher;

    private CreateTaskUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreateTaskUseCase(taskRepository, goalRepository, taskEnricher);
    }

    @Test
    void createsTaskWithRequiredFields() {
        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(taskEnricher.toResponse(any(Task.class)))
                .thenAnswer(invocation -> {
                    Task t = invocation.getArgument(0);
                    return new TaskResponse(
                            t.id(),
                            t.title(),
                            t.description(),
                            ApiPriority.fromDomain(t.priority()),
                            t.dueDate(),
                            com.lifeos.application.dto.TaskDto.ApiTaskStatus.fromDomain(t.status()),
                            t.goalId(),
                            java.util.List.of(),
                            new com.lifeos.application.dto.TaskDto.SubtaskSummaryResponse(0, 0),
                            t.createdAt(),
                            t.updatedAt(),
                            t.completedAt());
                });

        TaskResponse response = useCase.execute(new TaskCreateRequest("  Minha tarefa  ", null, ApiPriority.HIGH, null, null));

        assertThat(response.title()).isEqualTo("Minha tarefa");
        assertThat(response.priority()).isEqualTo(ApiPriority.HIGH);
        assertThat(response.status().toJson()).isEqualTo("pending");

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(captor.capture());
        Task saved = captor.getValue();
        assertThat(saved.title()).isEqualTo("Minha tarefa");
        assertThat(saved.priority()).isEqualTo(Priority.HIGH);
        assertThat(saved.status()).isEqualTo(TaskStatus.PENDING);
    }

    @Test
    void rejectsBlankTitle() {
        assertThatThrownBy(() -> useCase.execute(new TaskCreateRequest("   ", null, ApiPriority.MEDIUM, null, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Título é obrigatório");
    }

    @Test
    void rejectsEmptyTitle() {
        assertThatThrownBy(() -> useCase.execute(new TaskCreateRequest("", null, ApiPriority.LOW, null, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Título é obrigatório");
    }
}
