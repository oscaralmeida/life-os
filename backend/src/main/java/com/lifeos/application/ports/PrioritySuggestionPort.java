package com.lifeos.application.ports;

import com.lifeos.domain.Priority;
import java.util.Optional;

/** Porta de extensão IA: sugestão de prioridade (FR-017). */
public interface PrioritySuggestionPort {

    Optional<Priority> suggest(String title, String description);
}
