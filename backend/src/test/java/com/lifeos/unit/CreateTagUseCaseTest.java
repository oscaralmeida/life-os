package com.lifeos.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.lifeos.application.dto.TagDto.TagCreateRequest;
import com.lifeos.application.dto.TagDto.TagResponse;
import com.lifeos.application.ports.TagRepository;
import com.lifeos.application.usecases.CreateTagUseCase;
import com.lifeos.domain.Tag;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CreateTagUseCaseTest {

    @Mock
    private TagRepository tagRepository;

    private CreateTagUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreateTagUseCase(tagRepository);
    }

    @Test
    void createsNewTagWhenNameNotExists() {
        when(tagRepository.findByNameIgnoreCase("estudo")).thenReturn(Optional.empty());
        when(tagRepository.save(any(Tag.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TagResponse response = useCase.execute(new TagCreateRequest("  estudo  "));

        assertThat(response.name()).isEqualTo("estudo");
        verify(tagRepository).save(any(Tag.class));
    }

    @Test
    void returnsExistingTagWhenNameAlreadyExists() {
        UUID existingId = UUID.randomUUID();
        Tag existing = new Tag(existingId, "estudo", Instant.parse("2026-06-01T10:00:00Z"));
        when(tagRepository.findByNameIgnoreCase("estudo")).thenReturn(Optional.of(existing));

        TagResponse response = useCase.execute(new TagCreateRequest("Estudo"));

        assertThat(response.id()).isEqualTo(existingId);
        assertThat(response.name()).isEqualTo("estudo");
        verify(tagRepository, never()).save(any(Tag.class));
    }

    @Test
    void rejectsBlankName() {
        assertThatThrownBy(() -> useCase.execute(new TagCreateRequest("   ")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Nome é obrigatório");
    }
}
