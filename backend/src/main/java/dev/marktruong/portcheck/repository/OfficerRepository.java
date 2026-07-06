package dev.marktruong.portcheck.repository;

import dev.marktruong.portcheck.domain.Officer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OfficerRepository extends JpaRepository<Officer, Long> {

    Optional<Officer> findByUsername(String username);
}
