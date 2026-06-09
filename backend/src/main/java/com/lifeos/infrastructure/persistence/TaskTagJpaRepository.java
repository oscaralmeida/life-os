package com.lifeos.infrastructure.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskTagJpaRepository extends JpaRepository<TaskTagEntity, TaskTagId> {

    List<TaskTagEntity> findByTaskId(UUID taskId);

    void deleteByTaskId(UUID taskId);

    @Query("SELECT tt.taskId FROM TaskTagEntity tt WHERE tt.tagId IN :tagIds GROUP BY tt.taskId HAVING COUNT(DISTINCT tt.tagId) = :tagCount")
    List<UUID> findTaskIdsWithAllTags(@Param("tagIds") List<UUID> tagIds, @Param("tagCount") long tagCount);
}
