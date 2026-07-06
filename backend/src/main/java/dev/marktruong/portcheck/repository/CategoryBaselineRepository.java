package dev.marktruong.portcheck.repository;

import dev.marktruong.portcheck.domain.CategoryBaseline;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryBaselineRepository extends JpaRepository<CategoryBaseline, Long> {

    Optional<CategoryBaseline> findByHtsPrefix(String htsPrefix);
}
