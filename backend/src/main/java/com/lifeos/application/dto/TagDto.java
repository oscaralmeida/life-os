package com.lifeos.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.lifeos.domain.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class TagDto {

    private TagDto() {}

    public record TagCreateRequest(
            @NotBlank(message = "Nome é obrigatório")
                    @Size(min = 1, max = 50, message = "Nome deve ter entre 1 e 50 caracteres")
                    String name) {}

    public record TagResponse(UUID id, String name, @JsonProperty("created_at") Instant createdAt) {}

    public record TagListResponse(List<TagResponse> items) {}

    public record SetTaskTagsRequest(@JsonProperty("tag_ids") List<UUID> tagIds) {}

    public static TagResponse toResponse(Tag tag) {
        return new TagResponse(tag.id(), tag.name(), tag.createdAt());
    }
}
