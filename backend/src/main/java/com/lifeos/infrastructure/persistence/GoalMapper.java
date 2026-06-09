package com.lifeos.infrastructure.persistence;

import com.lifeos.domain.Goal;

final class GoalMapper {

    private GoalMapper() {}

    static Goal toDomain(GoalEntity entity) {
        return new Goal(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    static GoalEntity toEntity(Goal goal) {
        GoalEntity entity = new GoalEntity();
        entity.setId(goal.id());
        entity.setTitle(goal.title());
        entity.setDescription(goal.description());
        entity.setCreatedAt(goal.createdAt());
        entity.setUpdatedAt(goal.updatedAt());
        return entity;
    }
}
