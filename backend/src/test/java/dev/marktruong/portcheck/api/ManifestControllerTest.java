package dev.marktruong.portcheck.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.marktruong.portcheck.api.dto.ManifestDetailResponse;
import dev.marktruong.portcheck.api.dto.ManifestSummaryResponse;
import dev.marktruong.portcheck.domain.*;
import dev.marktruong.portcheck.service.ManifestNotFoundException;
import dev.marktruong.portcheck.service.ManifestService;
import dev.marktruong.portcheck.service.ReviewService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ManifestController.class)
@AutoConfigureMockMvc(addFilters = false)
class ManifestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ManifestService manifestService;

    @MockBean
    private ReviewService reviewService;

    @Test
    void filingValidManifestReturns201WithLocation() throws Exception {
        ManifestDetailResponse manifest = ManifestDetailResponse.from(manifest("E-2026-000042", ManifestStatus.CLEARED));
        when(manifestService.fileManifest(any())).thenReturn(manifest);

        mockMvc.perform(post("/api/v1/manifests")
                        .contentType("application/json")
                        .content(validRequestJson()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/manifests/E-2026-000042"))
                .andExpect(jsonPath("$.entryNumber").value("E-2026-000042"))
                .andExpect(jsonPath("$.status").value("CLEARED"));
    }

    @Test
    void filingInvalidManifestReturns400ProblemDetailWithFieldErrors() throws Exception {
        String invalidJson = """
                {
                  "importerEin": "",
                  "portCode": "2704",
                  "arrivalDate": "2026-07-06",
                  "lineItems": [
                    {"htsCode": "bad-code", "description": "x", "quantity": -1, "declaredValue": -5, "countryOfOrigin": "usa"}
                  ]
                }
                """;

        mockMvc.perform(post("/api/v1/manifests")
                        .contentType("application/json")
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.errors").exists());
    }

    @Test
    void getUnknownManifestReturns404ProblemDetail() throws Exception {
        when(manifestService.getByEntryNumber(anyString()))
                .thenThrow(new ManifestNotFoundException("E-2026-999999"));

        mockMvc.perform(get("/api/v1/manifests/E-2026-999999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"));
    }

    @Test
    void listManifestsReturnsPagedSummaries() throws Exception {
        ManifestSummaryResponse summary = ManifestSummaryResponse.from(manifest("E-2026-000001", ManifestStatus.FLAGGED));
        Page<ManifestSummaryResponse> page = new PageImpl<>(List.of(summary));
        when(manifestService.listManifests(any(), any(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/manifests").param("status", "FLAGGED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].entryNumber").value("E-2026-000001"));
    }

    private EntryManifest manifest(String entryNumber, ManifestStatus status) {
        Importer importer = new Importer("Acme Import Co.", "12-3456789", "US", BondStatus.ACTIVE);
        EntryManifest manifest = new EntryManifest(
                entryNumber, importer, "2704", LocalDate.now(), new BigDecimal("116000.00"), status);
        manifest.getLineItems().add(new LineItem(
                manifest, "8517.12.00", "Cellular phones", 200, new BigDecimal("116000.00"), "CN"));
        return manifest;
    }

    private String validRequestJson() {
        return """
                {
                  "importerEin": "12-3456789",
                  "portCode": "2704",
                  "arrivalDate": "2026-07-06",
                  "lineItems": [
                    {"htsCode": "8517.12.00", "description": "Cellular phones", "quantity": 200, "declaredValue": 116000.00, "countryOfOrigin": "CN"}
                  ]
                }
                """;
    }
}
