package com.lifeos.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.lifeos.application.dto.SubtaskDto.ApiSubtaskStatus;
import com.lifeos.application.dto.SubtaskDto.SubtaskResponse;
import com.lifeos.application.ports.SubtaskRepository;
import com.lifeos.application.usecases.UpdateSubtaskUseCase;
import com.lifeos.domain.NotFoundException;
import com.lifeos.domain.Subtask;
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
class UpdateSubtaskUseCaseTest {

    @Mock
    private SubtaskRepository subtaskRepository;

    private UpdateSubtaskUseCase useCase;
    private ObjectMapper objectMapper;
    private UUID subtaskId;
    private UUID parentTaskId;
    private Subtask existing;

    @BeforeEach
    void setUp() {
        useCase = new UpdateSubtaskUseCase(subtaskRepository);
        objectMapper = new ObjectMapper();
        subtaskId = UUID.randomUUID();
        parentTaskId = UUID.randomUUID();
        existing = new Subtask(
                subtaskId,
                parentTaskId,
                "Passo 1",
                TaskStatus.PENDING,
                Instant.parse("2026-06-01T10:00:00Z"),
                Instant.parse("2026-06-01T10:00:00Z"),
                null);
    }

    @Test
    void marksSubtaskAsCompleted() throws Exception {
        when(subtaskRepository.findById(subtaskId)).thenReturn(Optional.of(existing));
        when(subtaskRepository.save(any(Subtask.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ObjectNode body = objectMapper.createObjectNode();
        body.put("status", "completed");

        SubtaskResponse response = useCase.execute(subtaskId, body);

        assertThat(response.status()).isEqualTo(ApiSubtaskStatus.COMPLETED);
        assertThat(response.completedAt()).isNotNull();

        ArgumentCaptor<Subtask> captor = ArgumentCaptor.forClass(Subtask.class);
        verify(subtaskRepository).save(captor.capture());
        assertThat(captor.getValue().status()).isEqualTo(TaskStatus.COMPLETED);
    }

    @Test
    void reopensCompletedSubtask() throws Exception {
        Subtask completed = new Subtask(
                subtaskId,
                parentTaskId,
                "Passo 1",
                TaskStatus.COMPLETED,
                existing.createdAt(),
                existing.updatedAt(),
                Instant.parse("2026-06-02T10:00:00Z"));
        when(subtaskRepository.findById(subtaskId)).thenReturn(Optional.of(completed));
        when(subtaskRepository.save(any(Subtask.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ObjectNode body = objectMapper.createObjectNode();
        body.put("status", "pending");

        SubtaskResponse response = useCase.execute(subtaskId, body);

        assertThat(response.status()).isEqualTo(ApiSubtaskStatus.PENDING);
        assertThat(response.completedAt()).isNull();
    }

    @Test
    void throwsWhenSubtaskNotFound() {
        when(subtaskRepository.findById(subtaskId)).thenReturn(Optional.empty());

        ObjectNode body = objectMapper.createObjectNode();
        body.put("status", "completed");

        assertThatThrownBy(() -> useCase.execute(subtaskId, body))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Subtarefa não encontrada");
    }
}
