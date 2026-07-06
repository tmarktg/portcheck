package dev.marktruong.portcheck.repository;

import dev.marktruong.portcheck.domain.RiskFlag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RiskFlagRepository extends JpaRepository<RiskFlag, Long> {

    List<RiskFlag> findByResolvedFalse();
}
