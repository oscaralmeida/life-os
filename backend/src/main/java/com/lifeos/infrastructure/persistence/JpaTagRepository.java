package com.lifeos.infrastructure.persistence;

import com.lifeos.application.ports.TagRepository;
import com.lifeos.domain.Tag;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

public class JpaTagRepository implements TagRepository {

    private final TagJpaRepository tagJpaRepository;
    private final TaskTagJpaRepository taskTagJpaRepository;

    public JpaTagRepository(TagJpaRepository tagJpaRepository, TaskTagJpaRepository taskTagJpaRepository) {
        this.tagJpaRepository = tagJpaRepository;
        this.taskTagJpaRepository = taskTagJpaRepository;
    }

    @Override
    public Tag save(Tag tag) {
        TagEntity saved = tagJpaRepository.save(TagMapper.toEntity(tag));
        return TagMapper.toDomain(saved);
    }

    @Override
    public Optional<Tag> findById(UUID id) {
        return tagJpaRepository.findById(id).map(TagMapper::toDomain);
    }

    @Override
    public Optional<Tag> findByNameIgnoreCase(String name) {
        return tagJpaRepository.findByNameIgnoreCase(name.trim()).map(TagMapper::toDomain);
    }

    @Override
    public List<Tag> findAll() {
        return tagJpaRepository.findAll().stream().map(TagMapper::toDomain).toList();
    }

    @Override
    public List<Tag> findByIds(List<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return tagJpaRepository.findByIdIn(ids).stream().map(TagMapper::toDomain).toList();
    }

    @Override
    public List<Tag> findTagsByTaskId(UUID taskId) {
        return taskTagJpaRepository.findByTaskId(taskId).stream()
                .map(TaskTagEntity::getTagId)
                .map(tagJpaRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(TagMapper::toDomain)
                .toList();
    }

    @Override
    public Set<UUID> findTagIdsByTaskId(UUID taskId) {
        return new HashSet<>(taskTagJpaRepository.findByTaskId(taskId).stream()
                .map(TaskTagEntity::getTagId)
                .toList());
    }

    @Override
    @Transactional
    public void setTaskTags(UUID taskId, List<UUID> tagIds) {
        taskTagJpaRepository.deleteByTaskId(taskId);
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }
        for (UUID tagId : tagIds) {
            TaskTagEntity link = new TaskTagEntity();
            link.setTaskId(taskId);
            link.setTagId(tagId);
            taskTagJpaRepository.save(link);
        }
    }

    @Override
    public boolean existsById(UUID id) {
        return tagJpaRepository.existsById(id);
    }
}
