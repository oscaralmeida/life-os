package com.lifeos.infrastructure.web;

import com.lifeos.application.dto.TagDto.TagCreateRequest;
import com.lifeos.application.dto.TagDto.TagListResponse;
import com.lifeos.application.dto.TagDto.TagResponse;
import com.lifeos.application.usecases.CreateTagUseCase;
import com.lifeos.application.usecases.ListTagsUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tags")
public class TagController {

    private final CreateTagUseCase createTagUseCase;
    private final ListTagsUseCase listTagsUseCase;

    public TagController(CreateTagUseCase createTagUseCase, ListTagsUseCase listTagsUseCase) {
        this.createTagUseCase = createTagUseCase;
        this.listTagsUseCase = listTagsUseCase;
    }

    @GetMapping
    TagListResponse listTags() {
        return listTagsUseCase.execute();
    }

    @PostMapping
    ResponseEntity<TagResponse> createTag(@Valid @RequestBody TagCreateRequest request) {
        TagResponse created = createTagUseCase.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
