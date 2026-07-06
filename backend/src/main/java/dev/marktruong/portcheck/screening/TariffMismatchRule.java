package dev.marktruong.portcheck.screening;

import dev.marktruong.portcheck.domain.EntryManifest;
import dev.marktruong.portcheck.domain.LineItem;
import dev.marktruong.portcheck.domain.Severity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Flags line items whose free-text description suggests a different category
 * of goods than their HTS chapter implies (e.g. an electronics tariff code
 * paired with a textile-sounding description). The schema has no weight
 * field, so this substitutes for Project.md's literal "textile-range unit
 * weight" example with a keyword-vs-chapter heuristic.
 */
@Component
public class TariffMismatchRule implements ScreeningRule {

    static final String RULE_ID = "TARIFF_MISMATCH";

    private static final Set<String> ELECTRONICS_KEYWORDS =
            Set.of("phone", "computer", "laptop", "electronic", "circuit", "battery", "charger");
    private static final Set<String> TEXTILE_KEYWORDS =
            Set.of("cotton", "textile", "fabric", "shirt", "garment", "apparel", "wool", "knit");

    @Override
    public List<RiskFlagCandidate> evaluate(EntryManifest manifest) {
        return manifest.getLineItems().stream()
                .map(this::evaluateLineItem)
                .flatMap(Optional::stream)
                .toList();
    }

    private Optional<RiskFlagCandidate> evaluateLineItem(LineItem lineItem) {
        int chapter = Integer.parseInt(lineItem.getHtsCode().substring(0, 2));
        String description = lineItem.getDescription().toLowerCase(Locale.ROOT);

        if (isElectronicsChapter(chapter) && containsAny(description, TEXTILE_KEYWORDS)) {
            return Optional.of(mismatch(lineItem, "textile-sounding description under an electronics HTS chapter"));
        }
        if (isTextileChapter(chapter) && containsAny(description, ELECTRONICS_KEYWORDS)) {
            return Optional.of(mismatch(lineItem, "electronics-sounding description under a textile HTS chapter"));
        }
        return Optional.empty();
    }

    private boolean isElectronicsChapter(int chapter) {
        return chapter == 84 || chapter == 85;
    }

    private boolean isTextileChapter(int chapter) {
        return chapter >= 50 && chapter <= 63;
    }

    private boolean containsAny(String description, Set<String> keywords) {
        return keywords.stream().anyMatch(description::contains);
    }

    private RiskFlagCandidate mismatch(LineItem lineItem, String detail) {
        String reason = "HTS %s: %s".formatted(lineItem.getHtsCode(), detail);
        return new RiskFlagCandidate(RULE_ID, Severity.MEDIUM, reason);
    }
}
