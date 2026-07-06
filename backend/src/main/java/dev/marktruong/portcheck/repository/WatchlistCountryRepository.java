package dev.marktruong.portcheck.repository;

import dev.marktruong.portcheck.domain.WatchlistCountry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WatchlistCountryRepository extends JpaRepository<WatchlistCountry, Long> {

    Optional<WatchlistCountry> findByCountryAndActiveTrue(String country);
}
