package dev.marktruong.portcheck.api;

import dev.marktruong.portcheck.api.dto.ThroughputReportRow;
import dev.marktruong.portcheck.service.ReportingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReportingController.class)
@AutoConfigureMockMvc(addFilters = false)
class ReportingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReportingService reportingService;

    @Test
    void returnsTheThroughputReport() throws Exception {
        ThroughputReportRow row = new ThroughputReportRow("2704", LocalDate.of(2026, 6, 22), 3, 4.5, 0.75, 5.0);
        when(reportingService.getThroughputReport()).thenReturn(List.of(row));

        mockMvc.perform(get("/api/v1/reports/throughput"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].portCode").value("2704"))
                .andExpect(jsonPath("$[0].manifestsProcessed").value(3))
                .andExpect(jsonPath("$[0].avgTimeToDecisionHours").value(4.5))
                .andExpect(jsonPath("$[0].flagResolutionRate").value(0.75))
                .andExpect(jsonPath("$[0].portAvgTimeToDecisionHours").value(5.0));
    }
}
