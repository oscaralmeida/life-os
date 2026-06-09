package com.lifeos.infrastructure.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.lifeos.application.dto.SubtaskDto.SubtaskCreateRequest;
import com.lifeos.application.dto.SubtaskDto.SubtaskListResponse;
import com.lifeos.application.dto.SubtaskDto.SubtaskResponse;
import com.lifeos.application.usecases.CreateSubtaskUseCase;
import com.lifeos.application.usecases.DeleteSubtaskUseCase;
import com.lifeos.application.usecases.ListSubtasksUseCase;
import com.lifeos.application.usecases.UpdateSubtaskUseCase;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class SubtaskController {

    private final ListSubtasksUseCase listSubtasksUseCase;
    private final CreateSubtaskUseCase createSubtaskUseCase;
    private final UpdateSubtaskUseCase updateSubtaskUseCase;
    private final DeleteSubtaskUseCase deleteSubtaskUseCase;

    public SubtaskController(
            ListSubtasksUseCase listSubtasksUseCase,
            CreateSubtaskUseCase createSubtaskUseCase,
            UpdateSubtaskUseCase updateSubtaskUseCase,
            DeleteSubtaskUseCase deleteSubtaskUseCase) {
        this.listSubtasksUseCase = listSubtasksUseCase;
        this.createSubtaskUseCase = createSubtaskUseCase;
        this.updateSubtaskUseCase = updateSubtaskUseCase;
        this.deleteSubtaskUseCase = deleteSubtaskUseCase;
    }

    @GetMapping("/tasks/{taskId}/subtasks")
    SubtaskListResponse listSubtasks(@PathVariable UUID taskId) {
        return listSubtasksUseCase.execute(taskId);
    }

    @PostMapping("/tasks/{taskId}/subtasks")
    ResponseEntity<SubtaskResponse> createSubtask(
            @PathVariable UUID taskId, @Valid @RequestBody SubtaskCreateRequest request) {
        SubtaskResponse created = createSubtaskUseCase.execute(taskId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/subtasks/{subtaskId}")
    SubtaskResponse updateSubtask(@PathVariable UUID subtaskId, @RequestBody JsonNode body) {
        return updateSubtaskUseCase.execute(subtaskId, body);
    }

    @DeleteMapping("/subtasks/{subtaskId}")
    ResponseEntity<Void> deleteSubtask(@PathVariable UUID subtaskId) {
        deleteSubtaskUseCase.execute(subtaskId);
        return ResponseEntity.noContent().build();
    }
}
