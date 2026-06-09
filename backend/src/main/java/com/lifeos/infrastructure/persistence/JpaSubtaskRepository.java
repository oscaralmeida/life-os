package com.lifeos.infrastructure.persistence;

import com.lifeos.application.ports.SubtaskRepository;
import com.lifeos.domain.Subtask;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JpaSubtaskRepository implements SubtaskRepository {

    private final SubtaskJpaRepository jpaRepository;

    public JpaSubtaskRepository(SubtaskJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Subtask save(Subtask subtask) {
        SubtaskEntity saved = jpaRepository.save(SubtaskMapper.toEntity(subtask));
        return SubtaskMapper.toDomain(saved);
    }

    @Override
    public Optional<Subtask> findById(UUID id) {
        return jpaRepository.findById(id).map(SubtaskMapper::toDomain);
    }

    @Override
    public List<Subtask> findByParentTaskId(UUID parentTaskId) {
        return jpaRepository.findByParentTaskIdOrderByCreatedAtAsc(parentTaskId).stream()
                .map(SubtaskMapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public long countByParentTaskId(UUID parentTaskId) {
        return jpaRepository.countByParentTaskId(parentTaskId);
    }

    @Override
    public long countCompletedByParentTaskId(UUID parentTaskId) {
        return jpaRepository.countByParentTaskIdAndStatus(parentTaskId, "completed");
    }
}
