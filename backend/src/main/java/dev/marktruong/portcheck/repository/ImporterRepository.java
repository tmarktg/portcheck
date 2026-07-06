package dev.marktruong.portcheck.repository;

import dev.marktruong.portcheck.domain.Importer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ImporterRepository extends JpaRepository<Importer, Long> {

    Optional<Importer> findByEin(String ein);
}
