package com.lifeos.application.usecases;

import com.lifeos.application.ports.SubtaskRepository;
import com.lifeos.domain.NotFoundException;
import java.util.UUID;

public class DeleteSubtaskUseCase {

    private final SubtaskRepository subtaskRepository;

    public DeleteSubtaskUseCase(SubtaskRepository subtaskRepository) {
        this.subtaskRepository = subtaskRepository;
    }

    public void execute(UUID subtaskId) {
        if (subtaskRepository.findById(subtaskId).isEmpty()) {
            throw new NotFoundException("Subtarefa não encontrada");
        }
        subtaskRepository.deleteById(subtaskId);
    }
}
