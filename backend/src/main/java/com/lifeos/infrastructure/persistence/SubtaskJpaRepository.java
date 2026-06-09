package com.lifeos.infrastructure.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubtaskJpaRepository extends JpaRepository<SubtaskEntity, UUID> {

    List<SubtaskEntity> findByParentTaskIdOrderByCreatedAtAsc(UUID parentTaskId);

    long countByParentTaskId(UUID parentTaskId);

    long countByParentTaskIdAndStatus(UUID parentTaskId, String status);
}
