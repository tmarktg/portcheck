package dev.marktruong.portcheck.screening;

import dev.marktruong.portcheck.domain.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TariffMismatchRuleTest {

    private final TariffMismatchRule rule = new TariffMismatchRule();

    @Test
    void noCandidateWhenDescriptionMatchesElectronicsChapter() {
        EntryManifest manifest = manifestWithLineItem("8517.12.00", "Cellular phones");

        assertThat(rule.evaluate(manifest)).isEmpty();
    }

    @Test
    void flagsElectronicsChapterWithTextileDescription() {
        EntryManifest manifest = manifestWithLineItem("8517.12.00", "Cotton knit shirts");

        List<RiskFlagCandidate> candidates = rule.evaluate(manifest);

        assertThat(candidates).hasSize(1);
        assertThat(candidates.get(0).ruleId()).isEqualTo(TariffMismatchRule.RULE_ID);
        assertThat(candidates.get(0).severity()).isEqualTo(Severity.MEDIUM);
    }

    @Test
    void flagsTextileChapterWithElectronicsDescription() {
        EntryManifest manifest = manifestWithLineItem("6109.10.00", "Bluetooth computer accessory");

        assertThat(rule.evaluate(manifest)).hasSize(1);
    }

    @Test
    void noCandidateForChapterOutsideKnownRanges() {
        EntryManifest manifest = manifestWithLineItem("0901.21.00", "Roasted coffee");

        assertThat(rule.evaluate(manifest)).isEmpty();
    }

    private EntryManifest manifestWithLineItem(String htsCode, String description) {
        Importer importer = new Importer("Acme Import Co.", "12-3456789", "US", BondStatus.ACTIVE);
        EntryManifest manifest = new EntryManifest(
                "E-2026-000099", importer, "2704", LocalDate.now(), BigDecimal.TEN, ManifestStatus.SCREENING);
        manifest.getLineItems().add(new LineItem(manifest, htsCode, description, 10, BigDecimal.TEN, "US"));
        return manifest;
    }
}
