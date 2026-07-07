package dev.marktruong.portcheck.repository;

import dev.marktruong.portcheck.api.dto.ThroughputReportRow;
import dev.marktruong.portcheck.domain.*;
import dev.marktruong.portcheck.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(ReportingRepository.class)
class ReportingRepositoryTest extends AbstractIntegrationTest {

    private static final String PORT_CODE = "RPT-TEST";

    @Autowired
    private ReportingRepository reportingRepository;

    @Autowired
    private ImporterRepository importerRepository;

    @Autowired
    private EntryManifestRepository entryManifestRepository;

    @Autowired
    private RiskFlagRepository riskFlagRepository;

    @Autowired
    private ReviewActionRepository reviewActionRepository;

    @Autowired
    private OfficerRepository officerRepository;

    @Test
    void aggregatesManifestsProcessedTimeToDecisionAndFlagResolutionPerPortAndWeek() {
        Importer importer = importerRepository.save(
                new Importer("Reporting Test Importer", "33-3333333-TEST", "US", BondStatus.ACTIVE));
        Officer officer = officerRepository.save(new Officer("rpt-test-officer", "hash", OfficerRole.OFFICER));

        EntryManifest decidedManifest = entryManifestRepository.save(new EntryManifest(
                "E-RPT-000001", importer, PORT_CODE, LocalDate.now(), BigDecimal.TEN, ManifestStatus.CLEARED));
        RiskFlag resolvedFlag = new RiskFlag(decidedManifest, "RULE_A", Severity.HIGH, "test");
        resolvedFlag.setResolved(true);
        resolvedFlag.setResolvedBy(officer);
        riskFlagRepository.save(resolvedFlag);
        reviewActionRepository.save(
                new ReviewAction(decidedManifest, officer, ReviewDecision.CLEAR, "cleared in test"));

        EntryManifest undecidedManifest = entryManifestRepository.save(new EntryManifest(
                "E-RPT-000002", importer, PORT_CODE, LocalDate.now(), BigDecimal.TEN, ManifestStatus.FLAGGED));
        riskFlagRepository.save(new RiskFlag(undecidedManifest, "RULE_B", Severity.MEDIUM, "test"));

        List<ThroughputReportRow> rows = reportingRepository.findThroughputReport();

        ThroughputReportRow row = rows.stream()
                .filter(r -> r.portCode().equals(PORT_CODE))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No report row for " + PORT_CODE));

        assertThat(row.manifestsProcessed()).isEqualTo(2);
        // one resolved flag out of two total for this port/week
        assertThat(row.flagResolutionRate()).isEqualTo(0.5);
        // only the decided manifest contributes a time-to-decision sample, and it's ~immediate in this test
        assertThat(row.avgTimeToDecisionHours()).isNotNull().isLessThan(1.0);
        // single week for this port so far, so the window-function column matches the week's own average
        assertThat(row.portAvgTimeToDecisionHours()).isEqualTo(row.avgTimeToDecisionHours());
    }
}
