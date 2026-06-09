package com.lifeos.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.lifeos.application.TaskEnricher;
import com.lifeos.application.ports.GoalRepository;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.application.usecases.LinkTaskToGoalUseCase;
import com.lifeos.domain.NotFoundException;
import com.lifeos.domain.Priority;
import com.lifeos.domain.Task;
import com.lifeos.domain.TaskStatus;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkTaskToGoalUseCaseTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private GoalRepository goalRepository;

    @Mock
    private TaskEnricher taskEnricher;

    private LinkTaskToGoalUseCase useCase;
    private UUID taskId;
    private UUID goalA;
    private UUID goalB;
    private Task existingTask;

    @BeforeEach
    void setUp() {
        useCase = new LinkTaskToGoalUseCase(taskRepository, goalRepository, taskEnricher);
        taskId = UUID.randomUUID();
        goalA = UUID.randomUUID();
        goalB = UUID.randomUUID();
        existingTask = new Task(
                taskId,
                "Tarefa",
                null,
                Priority.MEDIUM,
                null,
                TaskStatus.PENDING,
                goalA,
                Instant.parse("2026-06-01T10:00:00Z"),
                Instant.parse("2026-06-01T10:00:00Z"),
                null);
    }

    @Test
    void linksTaskToGoal() {
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(existingTask));
        when(goalRepository.existsById(goalB)).thenReturn(true);
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        useCase.execute(taskId, goalB);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(captor.capture());
        assertThat(captor.getValue().goalId()).isEqualTo(goalB);
    }

    @Test
    void replacesPreviousGoalLink() {
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(existingTask));
        when(goalRepository.existsById(goalB)).thenReturn(true);
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        useCase.execute(taskId, goalB);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(captor.capture());
        assertThat(captor.getValue().goalId()).isEqualTo(goalB);
        assertThat(existingTask.goalId()).isEqualTo(goalA);
    }

    @Test
    void throwsWhenTaskNotFound() {
        when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(taskId, goalB))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Tarefa não encontrada");
    }

    @Test
    void throwsWhenGoalNotFound() {
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(existingTask));
        when(goalRepository.existsById(goalB)).thenReturn(false);

        assertThatThrownBy(() -> useCase.execute(taskId, goalB))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Meta não encontrada");
    }
}
