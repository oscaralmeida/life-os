package com.lifeos.application.ports;

import com.lifeos.domain.Tag;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface TagRepository {

    Tag save(Tag tag);

    Optional<Tag> findById(UUID id);

    Optional<Tag> findByNameIgnoreCase(String name);

    List<Tag> findAll();

    List<Tag> findByIds(List<UUID> ids);

    List<Tag> findTagsByTaskId(UUID taskId);

    Set<UUID> findTagIdsByTaskId(UUID taskId);

    void setTaskTags(UUID taskId, List<UUID> tagIds);

    boolean existsById(UUID id);
}
