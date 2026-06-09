package com.lifeos.application.usecases;

import com.lifeos.application.dto.TagDto;
import com.lifeos.application.dto.TagDto.TagCreateRequest;
import com.lifeos.application.dto.TagDto.TagResponse;
import com.lifeos.application.ports.TagRepository;
import com.lifeos.domain.Tag;
import java.time.Instant;
import java.util.UUID;

public class CreateTagUseCase {

    private final TagRepository tagRepository;

    public CreateTagUseCase(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    public TagResponse execute(TagCreateRequest request) {
        String name = request.name() != null ? request.name().trim() : "";
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Nome é obrigatório");
        }

        return tagRepository
                .findByNameIgnoreCase(name)
                .map(TagDto::toResponse)
                .orElseGet(() -> {
                    Tag tag = new Tag(UUID.randomUUID(), name, Instant.now());
                    Tag saved = tagRepository.save(tag);
                    return TagDto.toResponse(saved);
                });
    }
}
