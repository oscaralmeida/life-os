package com.lifeos.infrastructure.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskJpaRepository extends JpaRepository<TaskEntity, UUID> {

    List<TaskEntity> findByParentTaskIdIsNull();

    List<TaskEntity> findByParentTaskIdIsNullAndStatus(String status);

    List<TaskEntity> findByGoalIdAndParentTaskIdIsNull(UUID goalId);

    long countByGoalId(UUID goalId);
}
