package com.lifeos.application;

import com.lifeos.application.dto.SubtaskDto;
import com.lifeos.application.dto.TagDto;
import com.lifeos.application.dto.TaskDto;
import com.lifeos.application.dto.TaskDto.SubtaskSummaryResponse;
import com.lifeos.application.dto.TaskDto.TaskDetailResponse;
import com.lifeos.application.dto.TaskDto.TaskResponse;
import com.lifeos.application.ports.SubtaskRepository;
import com.lifeos.application.ports.TagRepository;
import com.lifeos.domain.Subtask;
import com.lifeos.domain.Tag;
import com.lifeos.domain.Task;
import java.util.List;

public class TaskEnricher {

    private final TagRepository tagRepository;
    private final SubtaskRepository subtaskRepository;

    public TaskEnricher(TagRepository tagRepository, SubtaskRepository subtaskRepository) {
        this.tagRepository = tagRepository;
        this.subtaskRepository = subtaskRepository;
    }

    public TaskResponse toResponse(Task task) {
        List<Tag> tags = tagRepository.findTagsByTaskId(task.id());
        SubtaskSummaryResponse summary = buildSummary(task.id());
        return TaskDto.toResponse(task, tags, summary);
    }

    public TaskDetailResponse toDetailResponse(Task task) {
        List<Tag> tags = tagRepository.findTagsByTaskId(task.id());
        SubtaskSummaryResponse summary = buildSummary(task.id());
        List<Subtask> subtasks = subtaskRepository.findByParentTaskId(task.id());
        return TaskDto.toDetailResponse(task, tags, summary, subtasks);
    }

    public List<TaskResponse> toResponses(List<Task> tasks) {
        return tasks.stream().map(this::toResponse).toList();
    }

    private SubtaskSummaryResponse buildSummary(java.util.UUID taskId) {
        long total = subtaskRepository.countByParentTaskId(taskId);
        long completed = subtaskRepository.countCompletedByParentTaskId(taskId);
        return new SubtaskSummaryResponse((int) total, (int) completed);
    }
}
