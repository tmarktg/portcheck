package dev.marktruong.portcheck.screening;

import dev.marktruong.portcheck.domain.EntryManifest;

import java.util.List;

/**
 * A single risk-detection rule. Implementations are discovered as Spring beans
 * and run as a chain by {@code ScreeningService} — each rule evaluates the
 * whole manifest independently and returns zero or more flag candidates.
 */
public interface ScreeningRule {

    List<RiskFlagCandidate> evaluate(EntryManifest manifest);
}
