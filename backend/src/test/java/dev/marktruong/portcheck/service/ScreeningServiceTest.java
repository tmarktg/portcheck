package dev.marktruong.portcheck.service;

import dev.marktruong.portcheck.domain.*;
import dev.marktruong.portcheck.repository.RiskFlagRepository;
import dev.marktruong.portcheck.screening.RiskFlagCandidate;
import dev.marktruong.portcheck.screening.ScreeningRule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScreeningServiceTest {

    @Mock
    private RiskFlagRepository riskFlagRepository;

    @Test
    void returnsFalseAndAttachesNoFlagsWhenNoRuleMatches() {
        ScreeningRule rule = manifest -> List.of();
        ScreeningService service = new ScreeningService(List.of(rule), riskFlagRepository);

        EntryManifest manifest = manifest();
        boolean flagged = service.screen(manifest);

        assertThat(flagged).isFalse();
        assertThat(manifest.getRiskFlags()).isEmpty();
    }

    @Test
    void attachesCandidatesAtOriginalSeverityWhenNoEscalationHistory() {
        ScreeningRule rule = manifest -> List.of(new RiskFlagCandidate("TEST_RULE", Severity.MEDIUM, "reason"));
        when(riskFlagRepository.countByManifest_Importer_IdAndResolvedFalseAndCreatedAtAfter(anyLong(), any()))
                .thenReturn(1L);
        ScreeningService service = new ScreeningService(List.of(rule), riskFlagRepository);

        EntryManifest manifest = manifest();
        boolean flagged = service.screen(manifest);

        assertThat(flagged).isTrue();
        assertThat(manifest.getRiskFlags()).hasSize(1);
        assertThat(manifest.getRiskFlags().get(0).getSeverity()).isEqualTo(Severity.MEDIUM);
    }

    @Test
    void escalatesAllCandidatesToHighWhenImporterHasThreeOrMoreUnresolvedFlagsInWindow() {
        ScreeningRule ruleA = manifest -> List.of(new RiskFlagCandidate("RULE_A", Severity.LOW, "a"));
        ScreeningRule ruleB = manifest -> List.of(new RiskFlagCandidate("RULE_B", Severity.MEDIUM, "b"));
        when(riskFlagRepository.countByManifest_Importer_IdAndResolvedFalseAndCreatedAtAfter(anyLong(), any()))
                .thenReturn(3L);
        ScreeningService service = new ScreeningService(List.of(ruleA, ruleB), riskFlagRepository);

        EntryManifest manifest = manifest();
        boolean flagged = service.screen(manifest);

        assertThat(flagged).isTrue();
        assertThat(manifest.getRiskFlags()).hasSize(2);
        assertThat(manifest.getRiskFlags())
                .extracting(RiskFlag::getSeverity)
                .containsOnly(Severity.HIGH);
    }

    private EntryManifest manifest() {
        Importer importer = new Importer("Acme Import Co.", "12-3456789", "US", BondStatus.ACTIVE);
        ReflectionTestUtils.setField(importer, "id", 1L);
        return new EntryManifest(
                "E-2026-000099", importer, "2704", LocalDate.now(), BigDecimal.TEN, ManifestStatus.SCREENING);
    }
}
