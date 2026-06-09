package com.lifeos.infrastructure.persistence;

import com.lifeos.domain.Tag;

final class TagMapper {

    private TagMapper() {}

    static Tag toDomain(TagEntity entity) {
        return new Tag(entity.getId(), entity.getName(), entity.getCreatedAt());
    }

    static TagEntity toEntity(Tag tag) {
        TagEntity entity = new TagEntity();
        entity.setId(tag.id());
        entity.setName(tag.name());
        entity.setCreatedAt(tag.createdAt());
        return entity;
    }
}
