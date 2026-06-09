package com.lifeos.infrastructure.ai;

import com.lifeos.application.ports.PrioritySuggestionPort;
import com.lifeos.domain.Priority;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class NoOpPrioritySuggestionAdapter implements PrioritySuggestionPort {

    @Override
    public Optional<Priority> suggest(String title, String description) {
        return Optional.empty();
    }
}
