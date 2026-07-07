package dev.marktruong.portcheck.service;

import dev.marktruong.portcheck.api.dto.ThroughputReportRow;
import dev.marktruong.portcheck.repository.ReportingRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Officer-facing analytics, same authorization bar as the review queue
 * ({@link ReviewService}) — not part of the public filing surface.
 */
@Service
public class ReportingService {

    private final ReportingRepository reportingRepository;

    public ReportingService(ReportingRepository reportingRepository) {
        this.reportingRepository = reportingRepository;
    }

    @PreAuthorize("hasAnyRole('OFFICER','SUPERVISOR')")
    @Transactional(readOnly = true)
    public List<ThroughputReportRow> getThroughputReport() {
        return reportingRepository.findThroughputReport();
    }
}
