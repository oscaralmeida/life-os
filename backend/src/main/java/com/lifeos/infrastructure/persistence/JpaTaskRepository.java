package com.lifeos.infrastructure.persistence;

import com.lifeos.application.ports.TaskRepository;
import com.lifeos.domain.Task;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public class JpaTaskRepository implements TaskRepository {

    private final TaskJpaRepository jpaRepository;

    public JpaTaskRepository(TaskJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Task save(Task task) {
        TaskEntity saved = jpaRepository.save(TaskMapper.toEntity(task));
        return TaskMapper.toDomain(saved);
    }

    @Override
    public Optional<Task> findById(UUID id) {
        return jpaRepository.findById(id).map(TaskMapper::toDomain);
    }

    @Override
    public List<Task> findAllTopLevel() {
        return jpaRepository.findByParentTaskIdIsNull().stream()
                .map(TaskMapper::toDomain)
                .toList();
    }

    @Override
    public List<Task> findPendingTopLevel() {
        return jpaRepository.findByParentTaskIdIsNullAndStatus("pending").stream()
                .map(TaskMapper::toDomain)
                .toList();
    }

    @Override
    public List<Task> findCompletedTopLevel() {
        return jpaRepository.findByParentTaskIdIsNullAndStatus("completed").stream()
                .map(TaskMapper::toDomain)
                .toList();
    }

    @Override
    public List<Task> findTopLevelByGoalId(UUID goalId) {
        return jpaRepository.findByGoalIdAndParentTaskIdIsNull(goalId).stream()
                .map(TaskMapper::toDomain)
                .toList();
    }

    @Override
    public long countByGoalId(UUID goalId) {
        return jpaRepository.countByGoalId(goalId);
    }
}
