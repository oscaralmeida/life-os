package com.lifeos.application.usecases;

import com.lifeos.application.TaskEnricher;
import com.lifeos.application.dto.TaskDto.TaskResponse;
import com.lifeos.application.ports.TagRepository;
import com.lifeos.application.ports.TaskRepository;
import com.lifeos.domain.NotFoundException;
import java.util.List;
import java.util.UUID;

public class SetTaskTagsUseCase {

    private final TaskRepository taskRepository;
    private final TagRepository tagRepository;
    private final TaskEnricher taskEnricher;

    public SetTaskTagsUseCase(
            TaskRepository taskRepository, TagRepository tagRepository, TaskEnricher taskEnricher) {
        this.taskRepository = taskRepository;
        this.tagRepository = tagRepository;
        this.taskEnricher = taskEnricher;
    }

    public TaskResponse execute(UUID taskId, List<UUID> tagIds) {
        var task = taskRepository.findById(taskId).orElseThrow(() -> new NotFoundException("Tarefa não encontrada"));

        List<UUID> ids = tagIds == null ? List.of() : tagIds;
        for (UUID tagId : ids) {
            if (!tagRepository.existsById(tagId)) {
                throw new NotFoundException("Etiqueta não encontrada: " + tagId);
            }
        }

        tagRepository.setTaskTags(taskId, ids);
        return taskEnricher.toResponse(task);
    }
}
