package dev.marktruong.portcheck.service;

import dev.marktruong.portcheck.api.dto.LineItemRequest;
import dev.marktruong.portcheck.api.dto.ManifestDetailResponse;
import dev.marktruong.portcheck.api.dto.ManifestFilingRequest;
import dev.marktruong.portcheck.api.dto.ManifestSummaryResponse;
import dev.marktruong.portcheck.domain.EntryManifest;
import dev.marktruong.portcheck.domain.Importer;
import dev.marktruong.portcheck.domain.LineItem;
import dev.marktruong.portcheck.domain.ManifestStatus;
import dev.marktruong.portcheck.repository.EntryManifestRepository;
import dev.marktruong.portcheck.repository.EntryManifestSpecifications;
import dev.marktruong.portcheck.repository.ImporterRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Year;

/**
 * Orchestrates manifest filing: resolves the importer, assigns the entry
 * number, computes the declared value from line items, runs screening, and
 * persists the result. Returns DTOs (not entities) from every method — lazy
 * associations (importer, line items, flags) are only safe to traverse while
 * the transaction backing this service is still open.
 */
@Service
@Transactional
public class ManifestService {

    private final ImporterRepository importerRepository;
    private final EntryManifestRepository entryManifestRepository;
    private final ScreeningService screeningService;

    public ManifestService(ImporterRepository importerRepository,
                            EntryManifestRepository entryManifestRepository,
                            ScreeningService screeningService) {
        this.importerRepository = importerRepository;
        this.entryManifestRepository = entryManifestRepository;
        this.screeningService = screeningService;
    }

    public ManifestDetailResponse fileManifest(ManifestFilingRequest request) {
        Importer importer = importerRepository.findByEin(request.importerEin())
                .orElseThrow(() -> new ImporterNotFoundException(request.importerEin()));

        BigDecimal declaredValue = request.lineItems().stream()
                .map(LineItemRequest::declaredValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        EntryManifest manifest = new EntryManifest(
                generateEntryNumber(), importer, request.portCode(), request.arrivalDate(),
                declaredValue, ManifestStatus.SCREENING);

        request.lineItems().forEach(lineItemRequest -> manifest.getLineItems().add(new LineItem(
                manifest,
                lineItemRequest.htsCode(),
                lineItemRequest.description(),
                lineItemRequest.quantity(),
                lineItemRequest.declaredValue(),
                lineItemRequest.countryOfOrigin())));

        boolean flagged = screeningService.screen(manifest);
        manifest.setStatus(flagged ? ManifestStatus.FLAGGED : ManifestStatus.CLEARED);

        return ManifestDetailResponse.from(entryManifestRepository.save(manifest));
    }

    @Transactional(readOnly = true)
    public ManifestDetailResponse getByEntryNumber(String entryNumber) {
        EntryManifest manifest = entryManifestRepository.findByEntryNumber(entryNumber)
                .orElseThrow(() -> new ManifestNotFoundException(entryNumber));
        return ManifestDetailResponse.from(manifest);
    }

    @Transactional(readOnly = true)
    public Page<ManifestSummaryResponse> listManifests(ManifestStatus status, String portCode, Pageable pageable) {
        Specification<EntryManifest> spec = Specification
                .where(EntryManifestSpecifications.hasStatus(status))
                .and(EntryManifestSpecifications.hasPortCode(portCode));
        return entryManifestRepository.findAll(spec, pageable).map(ManifestSummaryResponse::from);
    }

    private String generateEntryNumber() {
        long sequenceValue = entryManifestRepository.nextEntryNumberSequenceValue();
        return "E-%d-%06d".formatted(Year.now().getValue(), sequenceValue);
    }
}
