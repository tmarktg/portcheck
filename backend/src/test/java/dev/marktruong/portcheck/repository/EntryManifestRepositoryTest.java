package dev.marktruong.portcheck.repository;

import dev.marktruong.portcheck.domain.*;
import dev.marktruong.portcheck.support.AbstractIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EntryManifestRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private EntryManifestRepository entryManifestRepository;

    @Autowired
    private ImporterRepository importerRepository;

    private Importer importer;

    @BeforeEach
    void seedImporter() {
        // The shared Testcontainers Postgres (AbstractIntegrationTest) runs the real
        // Flyway migrations once per JVM, including V2's seed manifests — they persist
        // for the container's lifetime, so this class can't assume an empty table.
        // @DataJpaTest rolls back this transaction after each test method, so deleting
        // here doesn't affect other test classes sharing the container.
        entryManifestRepository.deleteAll();
        importer = importerRepository.save(new Importer("Acme Import Co.", "12-3456789-TEST", "US", BondStatus.ACTIVE));
        entryManifestRepository.save(manifest("E-TEST-000001", "2704", ManifestStatus.FLAGGED));
        entryManifestRepository.save(manifest("E-TEST-000002", "2704", ManifestStatus.CLEARED));
        entryManifestRepository.save(manifest("E-TEST-000003", "1601", ManifestStatus.FLAGGED));
    }

    @Test
    void filtersByStatusAndPortCode() {
        Specification<EntryManifest> spec = Specification
                .where(EntryManifestSpecifications.hasStatus(ManifestStatus.FLAGGED))
                .and(EntryManifestSpecifications.hasPortCode("2704"));

        Page<EntryManifest> result = entryManifestRepository.findAll(spec, PageRequest.of(0, 10));

        assertThat(result.getContent())
                .extracting(EntryManifest::getEntryNumber)
                .containsExactly("E-TEST-000001");
    }

    @Test
    void nullFiltersReturnEverything() {
        Specification<EntryManifest> spec = Specification
                .where(EntryManifestSpecifications.hasStatus(null))
                .and(EntryManifestSpecifications.hasPortCode(null));

        Page<EntryManifest> result = entryManifestRepository.findAll(spec, PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(3);
    }

    @Test
    void sequenceValuesAreMonotonicallyIncreasing() {
        long first = entryManifestRepository.nextEntryNumberSequenceValue();
        long second = entryManifestRepository.nextEntryNumberSequenceValue();

        assertThat(second).isGreaterThan(first);
    }

    private EntryManifest manifest(String entryNumber, String portCode, ManifestStatus status) {
        return new EntryManifest(entryNumber, importer, portCode, LocalDate.now(), BigDecimal.TEN, status);
    }
}
