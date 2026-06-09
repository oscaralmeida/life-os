package com.lifeos.infrastructure.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.lifeos.application.dto.GoalDto.LinkTaskGoalRequest;
import com.lifeos.application.dto.TagDto.SetTaskTagsRequest;
import com.lifeos.application.dto.TaskDto.TaskCreateRequest;
import com.lifeos.application.dto.TaskDto.TaskDetailResponse;
import com.lifeos.application.dto.TaskDto.TaskListResponse;
import com.lifeos.application.dto.TaskDto.TaskResponse;
import com.lifeos.application.usecases.CompletedTaskQuery;
import com.lifeos.application.usecases.PendingTaskQuery;
import com.lifeos.application.usecases.SetTaskTagsUseCase;
import com.lifeos.domain.Priority;
import com.lifeos.application.usecases.CompleteTaskUseCase;
import com.lifeos.application.usecases.CreateTaskUseCase;
import com.lifeos.application.usecases.GetTaskUseCase;
import com.lifeos.application.usecases.LinkTaskToGoalUseCase;
import com.lifeos.application.usecases.ListCompletedTasksUseCase;
import com.lifeos.application.usecases.ListPendingTasksUseCase;
import com.lifeos.application.usecases.UncompleteTaskUseCase;
import com.lifeos.application.usecases.UnlinkTaskFromGoalUseCase;
import com.lifeos.application.usecases.UpdateTaskUseCase;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final CreateTaskUseCase createTaskUseCase;
    private final ListPendingTasksUseCase listPendingTasksUseCase;
    private final ListCompletedTasksUseCase listCompletedTasksUseCase;
    private final CompleteTaskUseCase completeTaskUseCase;
    private final UpdateTaskUseCase updateTaskUseCase;
    private final GetTaskUseCase getTaskUseCase;
    private final UncompleteTaskUseCase uncompleteTaskUseCase;
    private final LinkTaskToGoalUseCase linkTaskToGoalUseCase;
    private final UnlinkTaskFromGoalUseCase unlinkTaskFromGoalUseCase;
    private final SetTaskTagsUseCase setTaskTagsUseCase;

    public TaskController(
            CreateTaskUseCase createTaskUseCase,
            ListPendingTasksUseCase listPendingTasksUseCase,
            ListCompletedTasksUseCase listCompletedTasksUseCase,
            CompleteTaskUseCase completeTaskUseCase,
            UpdateTaskUseCase updateTaskUseCase,
            GetTaskUseCase getTaskUseCase,
            UncompleteTaskUseCase uncompleteTaskUseCase,
            LinkTaskToGoalUseCase linkTaskToGoalUseCase,
            UnlinkTaskFromGoalUseCase unlinkTaskFromGoalUseCase,
            SetTaskTagsUseCase setTaskTagsUseCase) {
        this.createTaskUseCase = createTaskUseCase;
        this.listPendingTasksUseCase = listPendingTasksUseCase;
        this.listCompletedTasksUseCase = listCompletedTasksUseCase;
        this.completeTaskUseCase = completeTaskUseCase;
        this.updateTaskUseCase = updateTaskUseCase;
        this.getTaskUseCase = getTaskUseCase;
        this.uncompleteTaskUseCase = uncompleteTaskUseCase;
        this.linkTaskToGoalUseCase = linkTaskToGoalUseCase;
        this.unlinkTaskFromGoalUseCase = unlinkTaskFromGoalUseCase;
        this.setTaskTagsUseCase = setTaskTagsUseCase;
    }

    @GetMapping
    TaskListResponse listPendingTasks(
            @RequestParam(required = false) List<String> priority,
            @RequestParam(name = "due_before", required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate dueBefore,
            @RequestParam(name = "due_after", required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate dueAfter,
            @RequestParam(name = "tag_id", required = false) List<UUID> tagIds,
            @RequestParam(name = "goal_id", required = false) UUID goalId,
            @RequestParam(required = false) String cursor,
            @RequestParam(required = false) Integer limit) {
        List<Priority> priorities = parsePriorities(priority);
        PendingTaskQuery query =
                PendingTaskQuery.of(priorities, dueBefore, dueAfter, tagIds, goalId, cursor, limit);
        return listPendingTasksUseCase.execute(query);
    }

    @GetMapping("/completed")
    TaskListResponse listCompletedTasks(
            @RequestParam(name = "due_before", required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate dueBefore,
            @RequestParam(name = "due_after", required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate dueAfter,
            @RequestParam(required = false) String cursor,
            @RequestParam(required = false) Integer limit) {
        CompletedTaskQuery query = CompletedTaskQuery.of(dueBefore, dueAfter, cursor, limit);
        return listCompletedTasksUseCase.execute(query);
    }

    @PostMapping
    ResponseEntity<TaskResponse> createTask(@Valid @RequestBody TaskCreateRequest request) {
        TaskResponse created = createTaskUseCase.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{taskId}")
    TaskDetailResponse getTask(@PathVariable UUID taskId) {
        return getTaskUseCase.execute(taskId);
    }

    @PatchMapping("/{taskId}")
    TaskResponse updateTask(@PathVariable UUID taskId, @RequestBody JsonNode body) {
        return updateTaskUseCase.execute(taskId, body);
    }

    @PatchMapping("/{taskId}/complete")
    TaskResponse completeTask(@PathVariable UUID taskId) {
        return completeTaskUseCase.execute(taskId);
    }

    @PatchMapping("/{taskId}/uncomplete")
    TaskResponse uncompleteTask(@PathVariable UUID taskId) {
        return uncompleteTaskUseCase.execute(taskId);
    }

    @PutMapping("/{taskId}/goal")
    TaskResponse linkTaskToGoal(@PathVariable UUID taskId, @Valid @RequestBody LinkTaskGoalRequest request) {
        return linkTaskToGoalUseCase.execute(taskId, request.goalId());
    }

    @DeleteMapping("/{taskId}/goal")
    TaskResponse unlinkTaskFromGoal(@PathVariable UUID taskId) {
        return unlinkTaskFromGoalUseCase.execute(taskId);
    }

    @PutMapping("/{taskId}/tags")
    TaskResponse setTaskTags(@PathVariable UUID taskId, @Valid @RequestBody SetTaskTagsRequest request) {
        return setTaskTagsUseCase.execute(taskId, request.tagIds());
    }

    private static List<Priority> parsePriorities(List<String> priority) {
        if (priority == null || priority.isEmpty()) {
            return null;
        }
        List<Priority> result = new ArrayList<>();
        for (String value : priority) {
            result.add(Priority.valueOf(value.toUpperCase()));
        }
        return result;
    }
}
