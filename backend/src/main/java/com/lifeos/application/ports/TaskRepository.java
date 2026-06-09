package com.lifeos.application.ports;

import com.lifeos.domain.Task;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepository {

    Task save(Task task);

    Optional<Task> findById(UUID id);

    List<Task> findAllTopLevel();

    List<Task> findPendingTopLevel();

    List<Task> findCompletedTopLevel();

    List<Task> findTopLevelByGoalId(UUID goalId);

    long countByGoalId(UUID goalId);
}
