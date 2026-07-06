package dev.marktruong.portcheck.repository;

import dev.marktruong.portcheck.domain.ReviewAction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewActionRepository extends JpaRepository<ReviewAction, Long> {
}
