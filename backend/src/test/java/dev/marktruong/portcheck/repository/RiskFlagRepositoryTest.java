package dev.marktruong.portcheck.repository;

import dev.marktruong.portcheck.domain.*;
import dev.marktruong.portcheck.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RiskFlagRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private RiskFlagRepository riskFlagRepository;

    @Autowired
    private EntryManifestRepository entryManifestRepository;

    @Autowired
    private ImporterRepository importerRepository;

    @Test
    void countsOnlyUnresolvedFlagsWithinWindowForTargetImporter() {
        Importer targetImporter = importerRepository.save(
                new Importer("Target Importer", "11-1111111-TEST", "US", BondStatus.ACTIVE));
        Importer otherImporter = importerRepository.save(
                new Importer("Other Importer", "22-2222222-TEST", "US", BondStatus.ACTIVE));

        EntryManifest manifest = entryManifestRepository.save(new EntryManifest(
                "E-TEST-100001", targetImporter, "2704", LocalDate.now(), BigDecimal.TEN, ManifestStatus.FLAGGED));
        EntryManifest otherManifest = entryManifestRepository.save(new EntryManifest(
                "E-TEST-100002", otherImporter, "2704", LocalDate.now(), BigDecimal.TEN, ManifestStatus.FLAGGED));

        riskFlagRepository.save(unresolvedFlag(manifest, "RULE_A"));
        riskFlagRepository.save(unresolvedFlag(manifest, "RULE_B"));
        RiskFlag resolved = unresolvedFlag(manifest, "RULE_C");
        resolved.setResolved(true);
        riskFlagRepository.save(resolved);
        riskFlagRepository.save(unresolvedFlag(otherManifest, "RULE_A"));

        Instant since = Instant.now().minus(1, ChronoUnit.DAYS);

        long targetCount = riskFlagRepository
                .countByManifest_Importer_IdAndResolvedFalseAndCreatedAtAfter(targetImporter.getId(), since);
        long futureWindowCount = riskFlagRepository
                .countByManifest_Importer_IdAndResolvedFalseAndCreatedAtAfter(
                        targetImporter.getId(), Instant.now().plusSeconds(60));

        assertThat(targetCount).isEqualTo(2);
        assertThat(futureWindowCount).isZero();
    }

    private RiskFlag unresolvedFlag(EntryManifest manifest, String ruleId) {
        return new RiskFlag(manifest, ruleId, Severity.MEDIUM, "test reason");
    }
}
