package com.lifeos.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.lifeos.application.TaskEnricher;
import com.lifeos.application.dto.TaskDto.ApiPriority;
import com.lifeos.application.dto.TaskDto.ApiTaskStatus;
import com.lifeos.application.dto.TaskDto.SubtaskSummaryResponse;
import com.lifeos.application.dto.TaskDto.TaskResponse;
import com.lifeos.application.ports.TagRepository;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.application.usecases.SetTaskTagsUseCase;
import com.lifeos.domain.NotFoundException;
import com.lifeos.domain.Priority;
import com.lifeos.domain.Task;
import com.lifeos.domain.TaskStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SetTaskTagsUseCaseTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TagRepository tagRepository;

    @Mock
    private TaskEnricher taskEnricher;

    private SetTaskTagsUseCase useCase;
    private UUID taskId;
    private Task task;

    @BeforeEach
    void setUp() {
        useCase = new SetTaskTagsUseCase(taskRepository, tagRepository, taskEnricher);
        taskId = UUID.randomUUID();
        task = new Task(
                taskId,
                "Tarefa",
                null,
                Priority.MEDIUM,
                null,
                TaskStatus.PENDING,
                null,
                Instant.parse("2026-06-01T10:00:00Z"),
                Instant.parse("2026-06-01T10:00:00Z"),
                null);
    }

    @Test
    void associatesTagsWithTask() {
        UUID tagId1 = UUID.randomUUID();
        UUID tagId2 = UUID.randomUUID();
        List<UUID> tagIds = List.of(tagId1, tagId2);

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(tagRepository.existsById(tagId1)).thenReturn(true);
        when(tagRepository.existsById(tagId2)).thenReturn(true);
        when(taskEnricher.toResponse(task))
                .thenReturn(
                        new TaskResponse(
                                taskId,
                                "Tarefa",
                                null,
                                ApiPriority.MEDIUM,
                                null,
                                ApiTaskStatus.PENDING,
                                null,
                                List.of(),
                                new SubtaskSummaryResponse(0, 0),
                                task.createdAt(),
                                task.updatedAt(),
                                null));

        TaskResponse response = useCase.execute(taskId, tagIds);

        assertThat(response.id()).isEqualTo(taskId);
        verify(tagRepository).setTaskTags(eq(taskId), eq(tagIds));
    }

    @Test
    void clearsTagsWhenEmptyList() {
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(taskEnricher.toResponse(task))
                .thenReturn(
                        new TaskResponse(
                                taskId,
                                "Tarefa",
                                null,
                                ApiPriority.MEDIUM,
                                null,
                                ApiTaskStatus.PENDING,
                                null,
                                List.of(),
                                new SubtaskSummaryResponse(0, 0),
                                task.createdAt(),
                                task.updatedAt(),
                                null));

        useCase.execute(taskId, List.of());

        verify(tagRepository).setTaskTags(eq(taskId), eq(List.of()));
    }

    @Test
    void throwsWhenTaskNotFound() {
        when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(taskId, List.of()))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Tarefa não encontrada");
    }

    @Test
    void throwsWhenTagNotFound() {
        UUID missingTagId = UUID.randomUUID();
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(tagRepository.existsById(missingTagId)).thenReturn(false);

        assertThatThrownBy(() -> useCase.execute(taskId, List.of(missingTagId)))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Etiqueta não encontrada");
    }
}
