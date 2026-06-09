package com.lifeos.application.ports;

import com.lifeos.domain.Subtask;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubtaskRepository {

    Subtask save(Subtask subtask);

    Optional<Subtask> findById(UUID id);

    List<Subtask> findByParentTaskId(UUID parentTaskId);

    void deleteById(UUID id);

    long countByParentTaskId(UUID parentTaskId);

    long countCompletedByParentTaskId(UUID parentTaskId);
}
