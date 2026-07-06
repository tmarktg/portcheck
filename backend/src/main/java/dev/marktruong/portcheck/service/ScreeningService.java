package dev.marktruong.portcheck.service;

import dev.marktruong.portcheck.domain.EntryManifest;
import dev.marktruong.portcheck.domain.RiskFlag;
import dev.marktruong.portcheck.domain.Severity;
import dev.marktruong.portcheck.repository.RiskFlagRepository;
import dev.marktruong.portcheck.screening.RiskFlagCandidate;
import dev.marktruong.portcheck.screening.ScreeningRule;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Runs the {@link ScreeningRule} chain against a manifest and attaches the
 * resulting {@link RiskFlag}s. Importers with a history of unresolved flags
 * have every new flag escalated to HIGH severity — this is a cross-cutting
 * policy over the whole rule chain's output, not an independent detector, so
 * it lives here rather than as a fifth {@code ScreeningRule}.
 */
@Service
public class ScreeningService {

    static final int ESCALATION_LOOKBACK_DAYS = 90;
    static final int ESCALATION_THRESHOLD = 3;

    private final List<ScreeningRule> rules;
    private final RiskFlagRepository riskFlagRepository;

    public ScreeningService(List<ScreeningRule> rules, RiskFlagRepository riskFlagRepository) {
        this.rules = rules;
        this.riskFlagRepository = riskFlagRepository;
    }

    /**
     * Evaluates the manifest and attaches any resulting risk flags to it.
     *
     * @return true if one or more flags were generated
     */
    public boolean screen(EntryManifest manifest) {
        List<RiskFlagCandidate> candidates = rules.stream()
                .flatMap(rule -> rule.evaluate(manifest).stream())
                .toList();

        if (candidates.isEmpty()) {
            return false;
        }

        boolean escalate = hasEscalationHistory(manifest);
        candidates.stream()
                .map(candidate -> toRiskFlag(manifest, candidate, escalate))
                .forEach(manifest.getRiskFlags()::add);

        return true;
    }

    private boolean hasEscalationHistory(EntryManifest manifest) {
        Instant since = Instant.now().minus(ESCALATION_LOOKBACK_DAYS, ChronoUnit.DAYS);
        long unresolvedCount = riskFlagRepository.countByManifest_Importer_IdAndResolvedFalseAndCreatedAtAfter(
                manifest.getImporter().getId(), since);
        return unresolvedCount >= ESCALATION_THRESHOLD;
    }

    private RiskFlag toRiskFlag(EntryManifest manifest, RiskFlagCandidate candidate, boolean escalate) {
        Severity severity = escalate ? Severity.HIGH : candidate.severity();
        return new RiskFlag(manifest, candidate.ruleId(), severity, candidate.reason());
    }
}
