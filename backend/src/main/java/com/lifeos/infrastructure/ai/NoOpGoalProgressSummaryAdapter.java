package com.lifeos.infrastructure.ai;

import com.lifeos.application.ports.GoalProgressSummaryPort;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class NoOpGoalProgressSummaryAdapter implements GoalProgressSummaryPort {

    @Override
    public Optional<String> summarize(UUID goalId) {
        return Optional.empty();
    }
}
