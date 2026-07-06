package dev.marktruong.portcheck.screening;

import dev.marktruong.portcheck.domain.*;
import dev.marktruong.portcheck.repository.CategoryBaselineRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ValueDeviationRuleTest {

    @Mock
    private CategoryBaselineRepository categoryBaselineRepository;

    @InjectMocks
    private ValueDeviationRule rule;

    @Test
    void noCandidateWhenNoBaselineExistsForHtsPrefix() {
        when(categoryBaselineRepository.findByHtsPrefix("9999")).thenReturn(Optional.empty());
        EntryManifest manifest = manifestWithLineItem("9999.10.00", 10, new BigDecimal("100.00"));

        List<RiskFlagCandidate> candidates = rule.evaluate(manifest);

        assertThat(candidates).isEmpty();
    }

    @Test
    void noCandidateWhenWithinDeviationThreshold() {
        when(categoryBaselineRepository.findByHtsPrefix("8471"))
                .thenReturn(Optional.of(new CategoryBaseline("8471", new BigDecimal("400.00"), "laptops")));
        // unit value 450, baseline 400 -> 12.5% deviation, under 60%
        EntryManifest manifest = manifestWithLineItem("8471.30.01", 100, new BigDecimal("45000.00"));

        List<RiskFlagCandidate> candidates = rule.evaluate(manifest);

        assertThat(candidates).isEmpty();
    }

    @Test
    void flagsLineItemExceedingDeviationThreshold() {
        when(categoryBaselineRepository.findByHtsPrefix("8517"))
                .thenReturn(Optional.of(new CategoryBaseline("8517", new BigDecimal("300.00"), "phones")));
        // unit value 580, baseline 300 -> 93.3% deviation, over 60%
        EntryManifest manifest = manifestWithLineItem("8517.12.00", 200, new BigDecimal("116000.00"));

        List<RiskFlagCandidate> candidates = rule.evaluate(manifest);

        assertThat(candidates).hasSize(1);
        RiskFlagCandidate candidate = candidates.get(0);
        assertThat(candidate.ruleId()).isEqualTo(ValueDeviationRule.RULE_ID);
        assertThat(candidate.severity()).isEqualTo(Severity.HIGH);
        assertThat(candidate.reason()).contains("8517.12.00");
    }

    private EntryManifest manifestWithLineItem(String htsCode, int quantity, BigDecimal declaredValue) {
        Importer importer = new Importer("Acme Import Co.", "12-3456789", "US", BondStatus.ACTIVE);
        EntryManifest manifest = new EntryManifest(
                "E-2026-000099", importer, "2704", LocalDate.now(), declaredValue, ManifestStatus.SCREENING);
        manifest.getLineItems().add(new LineItem(manifest, htsCode, "test item", quantity, declaredValue, "US"));
        return manifest;
    }
}
