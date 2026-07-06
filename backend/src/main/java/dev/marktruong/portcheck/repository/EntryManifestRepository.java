package dev.marktruong.portcheck.repository;

import dev.marktruong.portcheck.domain.EntryManifest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface EntryManifestRepository
        extends JpaRepository<EntryManifest, Long>, JpaSpecificationExecutor<EntryManifest> {

    Optional<EntryManifest> findByEntryNumber(String entryNumber);

    @Query(value = "SELECT nextval('manifest_entry_seq')", nativeQuery = true)
    long nextEntryNumberSequenceValue();

    /**
     * Flagged manifests ordered by their highest unresolved flag severity,
     * then by age (oldest first) — the officer review queue.
     */
    @Query(value = """
            SELECT m FROM EntryManifest m JOIN m.riskFlags f
            WHERE m.status = dev.marktruong.portcheck.domain.ManifestStatus.FLAGGED AND f.resolved = false
            GROUP BY m
            ORDER BY MAX(CASE f.severity
                WHEN dev.marktruong.portcheck.domain.Severity.HIGH THEN 3
                WHEN dev.marktruong.portcheck.domain.Severity.MEDIUM THEN 2
                ELSE 1 END) DESC, m.createdAt ASC
            """,
            countQuery = """
            SELECT COUNT(DISTINCT m) FROM EntryManifest m JOIN m.riskFlags f
            WHERE m.status = dev.marktruong.portcheck.domain.ManifestStatus.FLAGGED AND f.resolved = false
            """)
    Page<EntryManifest> findQueue(Pageable pageable);
}
