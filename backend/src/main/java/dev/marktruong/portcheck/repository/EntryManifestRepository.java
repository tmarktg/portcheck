package dev.marktruong.portcheck.repository;

import dev.marktruong.portcheck.domain.EntryManifest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface EntryManifestRepository
        extends JpaRepository<EntryManifest, Long>, JpaSpecificationExecutor<EntryManifest> {

    Optional<EntryManifest> findByEntryNumber(String entryNumber);

    @Query(value = "SELECT nextval('manifest_entry_seq')", nativeQuery = true)
    long nextEntryNumberSequenceValue();
}
