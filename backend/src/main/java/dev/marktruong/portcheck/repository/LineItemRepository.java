package dev.marktruong.portcheck.repository;

import dev.marktruong.portcheck.domain.LineItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LineItemRepository extends JpaRepository<LineItem, Long> {
}
