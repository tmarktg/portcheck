package dev.marktruong.portcheck.screening;

import dev.marktruong.portcheck.domain.CategoryBaseline;
import dev.marktruong.portcheck.domain.EntryManifest;
import dev.marktruong.portcheck.domain.LineItem;
import dev.marktruong.portcheck.domain.Severity;
import dev.marktruong.portcheck.repository.CategoryBaselineRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

/**
 * Flags line items whose declared unit value deviates more than 60% from the
 * category baseline for their HTS heading (first 4 digits of the tariff code).
 */
@Component
public class ValueDeviationRule implements ScreeningRule {

    static final String RULE_ID = "VALUE_DEVIATION";
    private static final BigDecimal DEVIATION_THRESHOLD = new BigDecimal("0.60");

    private final CategoryBaselineRepository categoryBaselineRepository;

    public ValueDeviationRule(CategoryBaselineRepository categoryBaselineRepository) {
        this.categoryBaselineRepository = categoryBaselineRepository;
    }

    @Override
    public List<RiskFlagCandidate> evaluate(EntryManifest manifest) {
        return manifest.getLineItems().stream()
                .map(this::evaluateLineItem)
                .flatMap(Optional::stream)
                .toList();
    }

    private Optional<RiskFlagCandidate> evaluateLineItem(LineItem lineItem) {
        String htsPrefix = lineItem.getHtsCode().substring(0, 4);
        return categoryBaselineRepository.findByHtsPrefix(htsPrefix)
                .flatMap(baseline -> flagIfDeviating(lineItem, baseline));
    }

    private Optional<RiskFlagCandidate> flagIfDeviating(LineItem lineItem, CategoryBaseline baseline) {
        BigDecimal unitValue = lineItem.getDeclaredValue()
                .divide(BigDecimal.valueOf(lineItem.getQuantity()), 4, RoundingMode.HALF_UP);
        BigDecimal baselineValue = baseline.getBaselineUnitValue();
        BigDecimal deviation = unitValue.subtract(baselineValue).abs()
                .divide(baselineValue, 4, RoundingMode.HALF_UP);

        if (deviation.compareTo(DEVIATION_THRESHOLD) <= 0) {
            return Optional.empty();
        }

        String reason = "Declared unit value %.2f for HTS %s deviates %.0f%% from category baseline %.2f"
                .formatted(unitValue, lineItem.getHtsCode(), deviation.doubleValue() * 100, baselineValue);
        return Optional.of(new RiskFlagCandidate(RULE_ID, Severity.HIGH, reason));
    }
}
