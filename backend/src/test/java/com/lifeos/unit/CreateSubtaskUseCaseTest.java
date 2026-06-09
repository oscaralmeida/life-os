package com.lifeos.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.lifeos.application.dto.SubtaskDto.SubtaskCreateRequest;
import com.lifeos.application.dto.SubtaskDto.SubtaskResponse;
import com.lifeos.application.ports.SubtaskRepository;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.application.usecases.CreateSubtaskUseCase;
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
class CreateSubtaskUseCaseTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private SubtaskRepository subtaskRepository;

    private CreateSubtaskUseCase useCase;
    private UUID parentTaskId;

    @BeforeEach
    void setUp() {
        useCase = new CreateSubtaskUseCase(taskRepository, subtaskRepository);
        parentTaskId = UUID.randomUUID();
    }

    @Test
    void createsSubtaskForExistingParent() {
        Task parent = new Task(
                parentTaskId,
                "Principal",
                null,
                Priority.HIGH,
                null,
                TaskStatus.PENDING,
                null,
                Instant.now(),
                Instant.now(),
                null);
        when(taskRepository.findById(parentTaskId)).thenReturn(Optional.of(parent));
        when(subtaskRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        SubtaskResponse response = useCase.execute(parentTaskId, new SubtaskCreateRequest("  Passo 1  "));

        assertThat(response.title()).isEqualTo("Passo 1");
        assertThat(response.parentTaskId()).isEqualTo(parentTaskId);
        assertThat(response.status()).isEqualTo(com.lifeos.application.dto.SubtaskDto.ApiSubtaskStatus.PENDING);

        ArgumentCaptor<com.lifeos.domain.Subtask> captor = ArgumentCaptor.forClass(com.lifeos.domain.Subtask.class);
        verify(subtaskRepository).save(captor.capture());
        assertThat(captor.getValue().parentTaskId()).isEqualTo(parentTaskId);
    }

    @Test
    void rejectsBlankTitle() {
        when(taskRepository.findById(parentTaskId))
                .thenReturn(
                        Optional.of(
                                new Task(
                                        parentTaskId,
                                        "Principal",
                                        null,
                                        Priority.HIGH,
                                        null,
                                        TaskStatus.PENDING,
                                        null,
                                        Instant.now(),
                                        Instant.now(),
                                        null)));

        assertThatThrownBy(() -> useCase.execute(parentTaskId, new SubtaskCreateRequest("   ")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Título é obrigatório");
    }

    @Test
    void throwsWhenParentTaskNotFound() {
        when(taskRepository.findById(parentTaskId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(parentTaskId, new SubtaskCreateRequest("Passo 1")))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Tarefa não encontrada");
    }
}
