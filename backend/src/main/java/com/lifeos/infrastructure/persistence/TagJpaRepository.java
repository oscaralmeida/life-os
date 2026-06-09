package com.lifeos.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TagJpaRepository extends JpaRepository<TagEntity, UUID> {

    @Query("SELECT t FROM TagEntity t WHERE LOWER(t.name) = LOWER(:name)")
    Optional<TagEntity> findByNameIgnoreCase(@Param("name") String name);

    List<TagEntity> findByIdIn(List<UUID> ids);
}
