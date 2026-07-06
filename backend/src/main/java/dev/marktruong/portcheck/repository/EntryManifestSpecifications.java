package dev.marktruong.portcheck.repository;

import dev.marktruong.portcheck.domain.EntryManifest;
import dev.marktruong.portcheck.domain.ManifestStatus;
import org.springframework.data.jpa.domain.Specification;

public final class EntryManifestSpecifications {

    private EntryManifestSpecifications() {
    }

    public static Specification<EntryManifest> hasStatus(ManifestStatus status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<EntryManifest> hasPortCode(String portCode) {
        return (root, query, cb) ->
                (portCode == null || portCode.isBlank()) ? null : cb.equal(root.get("portCode"), portCode);
    }
}
