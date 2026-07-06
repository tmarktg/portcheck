package dev.marktruong.portcheck.service;

import dev.marktruong.portcheck.api.dto.LineItemRequest;
import dev.marktruong.portcheck.api.dto.ManifestDetailResponse;
import dev.marktruong.portcheck.api.dto.ManifestFilingRequest;
import dev.marktruong.portcheck.domain.*;
import dev.marktruong.portcheck.repository.EntryManifestRepository;
import dev.marktruong.portcheck.repository.ImporterRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ManifestServiceTest {

    @Mock
    private ImporterRepository importerRepository;

    @Mock
    private EntryManifestRepository entryManifestRepository;

    @Mock
    private ScreeningService screeningService;

    private ManifestService manifestService;

    private final Importer importer = new Importer("Acme Import Co.", "12-3456789", "US", BondStatus.ACTIVE);

    private void setUp() {
        manifestService = new ManifestService(importerRepository, entryManifestRepository, screeningService);
    }

    @Test
    void throwsWhenImporterEinIsUnknown() {
        setUp();
        when(importerRepository.findByEin("00-0000000")).thenReturn(Optional.empty());
        ManifestFilingRequest request = filingRequest("00-0000000");

        assertThatThrownBy(() -> manifestService.fileManifest(request))
                .isInstanceOf(ImporterNotFoundException.class);
    }

    @Test
    void computesDeclaredValueAndAssignsGeneratedEntryNumber() {
        setUp();
        when(importerRepository.findByEin("12-3456789")).thenReturn(Optional.of(importer));
        when(entryManifestRepository.nextEntryNumberSequenceValue()).thenReturn(42L);
        when(screeningService.screen(any())).thenReturn(false);
        when(entryManifestRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ManifestDetailResponse saved = manifestService.fileManifest(filingRequest("12-3456789"));

        assertThat(saved.entryNumber()).isEqualTo("E-%d-000042".formatted(Year.now().getValue()));
        assertThat(saved.declaredValue()).isEqualByComparingTo("116000.00");
        assertThat(saved.status()).isEqualTo(ManifestStatus.CLEARED);
    }

    @Test
    void setsStatusFlaggedWhenScreeningServiceDetectsRisk() {
        setUp();
        when(importerRepository.findByEin("12-3456789")).thenReturn(Optional.of(importer));
        when(entryManifestRepository.nextEntryNumberSequenceValue()).thenReturn(1L);
        when(screeningService.screen(any())).thenReturn(true);
        ArgumentCaptor<EntryManifest> captor = ArgumentCaptor.forClass(EntryManifest.class);
        when(entryManifestRepository.save(captor.capture())).thenAnswer(invocation -> invocation.getArgument(0));

        manifestService.fileManifest(filingRequest("12-3456789"));

        assertThat(captor.getValue().getStatus()).isEqualTo(ManifestStatus.FLAGGED);
    }

    @Test
    void throwsWhenEntryNumberNotFound() {
        setUp();
        when(entryManifestRepository.findByEntryNumber("E-2026-999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> manifestService.getByEntryNumber("E-2026-999999"))
                .isInstanceOf(ManifestNotFoundException.class);
    }

    private ManifestFilingRequest filingRequest(String ein) {
        LineItemRequest lineItem = new LineItemRequest(
                "8517.12.00", "Cellular phones", 200, new BigDecimal("116000.00"), "CN");
        return new ManifestFilingRequest(ein, "2704", LocalDate.now(), List.of(lineItem));
    }
}
