package com.lifeos.application.ports;

import com.lifeos.domain.Goal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GoalRepository {

    Goal save(Goal goal);

    Optional<Goal> findById(UUID id);

    List<Goal> findAll();

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
