package com.lifeos.application.ports;

import java.util.Optional;
import java.util.UUID;

/** Porta de extensão IA: resumo de progresso da meta (FR-017). */
public interface GoalProgressSummaryPort {

    Optional<String> summarize(UUID goalId);
}
