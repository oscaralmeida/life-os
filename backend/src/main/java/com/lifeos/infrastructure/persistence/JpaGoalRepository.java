package com.lifeos.infrastructure.persistence;

import com.lifeos.application.ports.GoalRepository;
import com.lifeos.domain.Goal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JpaGoalRepository implements GoalRepository {

    private final GoalJpaRepository jpaRepository;

    public JpaGoalRepository(GoalJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Goal save(Goal goal) {
        GoalEntity saved = jpaRepository.save(GoalMapper.toEntity(goal));
        return GoalMapper.toDomain(saved);
    }

    @Override
    public Optional<Goal> findById(UUID id) {
        return jpaRepository.findById(id).map(GoalMapper::toDomain);
    }

    @Override
    public List<Goal> findAll() {
        return jpaRepository.findAll().stream().map(GoalMapper::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }
}
