package com.lifeos.application.usecases;

import com.lifeos.application.dto.SubtaskDto;
import com.lifeos.application.dto.SubtaskDto.SubtaskListResponse;
import com.lifeos.application.dto.SubtaskDto.SubtaskResponse;
import com.lifeos.application.ports.SubtaskRepository;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.domain.NotFoundException;
import java.util.UUID;

public class ListSubtasksUseCase {

    private final TaskRepository taskRepository;
    private final SubtaskRepository subtaskRepository;

    public ListSubtasksUseCase(TaskRepository taskRepository, SubtaskRepository subtaskRepository) {
        this.taskRepository = taskRepository;
        this.subtaskRepository = subtaskRepository;
    }

    public SubtaskListResponse execute(UUID parentTaskId) {
        taskRepository.findById(parentTaskId).orElseThrow(() -> new NotFoundException("Tarefa não encontrada"));

        java.util.List<SubtaskResponse> items = subtaskRepository.findByParentTaskId(parentTaskId).stream()
                .map(SubtaskDto::toResponse)
                .toList();
        return new SubtaskListResponse(items);
    }
}
