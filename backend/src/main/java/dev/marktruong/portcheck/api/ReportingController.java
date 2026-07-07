package dev.marktruong.portcheck.api;

import dev.marktruong.portcheck.api.dto.ThroughputReportRow;
import dev.marktruong.portcheck.service.ReportingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportingController {

    private final ReportingService reportingService;

    public ReportingController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @GetMapping("/throughput")
    public List<ThroughputReportRow> getThroughputReport() {
        return reportingService.getThroughputReport();
    }
}
