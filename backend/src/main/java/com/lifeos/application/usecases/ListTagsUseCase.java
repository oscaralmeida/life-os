package com.lifeos.application.usecases;

import com.lifeos.application.dto.TagDto;
import com.lifeos.application.dto.TagDto.TagListResponse;
import com.lifeos.application.dto.TagDto.TagResponse;
import com.lifeos.application.ports.TagRepository;

public class ListTagsUseCase {

    private final TagRepository tagRepository;

    public ListTagsUseCase(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    public TagListResponse execute() {
        java.util.List<TagResponse> items =
                tagRepository.findAll().stream().map(TagDto::toResponse).toList();
        return new TagListResponse(items);
    }
}
