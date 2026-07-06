package dev.marktruong.portcheck.service;

import dev.marktruong.portcheck.api.dto.DecisionRequest;
import dev.marktruong.portcheck.api.dto.ManifestDetailResponse;
import dev.marktruong.portcheck.api.dto.QueueItemResponse;
import dev.marktruong.portcheck.domain.EntryManifest;
import dev.marktruong.portcheck.domain.ManifestStatus;
import dev.marktruong.portcheck.domain.Officer;
import dev.marktruong.portcheck.domain.OfficerRole;
import dev.marktruong.portcheck.domain.ReviewAction;
import dev.marktruong.portcheck.domain.ReviewDecision;
import dev.marktruong.portcheck.domain.RiskFlag;
import dev.marktruong.portcheck.domain.Severity;
import dev.marktruong.portcheck.repository.EntryManifestRepository;
import dev.marktruong.portcheck.repository.OfficerRepository;
import dev.marktruong.portcheck.repository.ReviewActionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The officer review workflow: the flagged-manifest queue and recording
 * CLEAR/HOLD/REQUEST_INFO decisions. Both entry points require an
 * authenticated officer (declarative method security); overriding an
 * unresolved HIGH severity flag additionally requires SUPERVISOR — that
 * check is data-dependent (needs the manifest's current flags) so it's
 * plain Java here rather than a static {@code @PreAuthorize} expression.
 */
@Service
@Transactional
public class ReviewService {

    private final EntryManifestRepository entryManifestRepository;
    private final OfficerRepository officerRepository;
    private final ReviewActionRepository reviewActionRepository;

    public ReviewService(EntryManifestRepository entryManifestRepository,
                          OfficerRepository officerRepository,
                          ReviewActionRepository reviewActionRepository) {
        this.entryManifestRepository = entryManifestRepository;
        this.officerRepository = officerRepository;
        this.reviewActionRepository = reviewActionRepository;
    }

    @PreAuthorize("hasAnyRole('OFFICER','SUPERVISOR')")
    @Transactional(readOnly = true)
    public Page<QueueItemResponse> getQueue(Pageable pageable) {
        return entryManifestRepository.findQueue(pageable).map(QueueItemResponse::from);
    }

    @PreAuthorize("hasAnyRole('OFFICER','SUPERVISOR')")
    public ManifestDetailResponse recordDecision(String entryNumber, DecisionRequest request, String actingUsername) {
        EntryManifest manifest = entryManifestRepository.findByEntryNumber(entryNumber)
                .orElseThrow(() -> new ManifestNotFoundException(entryNumber));

        if (manifest.getStatus() != ManifestStatus.FLAGGED) {
            throw new ManifestNotAwaitingDecisionException(entryNumber, manifest.getStatus());
        }

        Officer officer = officerRepository.findByUsername(actingUsername)
                .orElseThrow(() -> new IllegalStateException("Authenticated officer not found: " + actingUsername));

        if (hasUnresolvedHighSeverityFlag(manifest) && officer.getRole() != OfficerRole.SUPERVISOR) {
            throw new AccessDeniedException(
                    "SUPERVISOR role required to override a manifest with an unresolved HIGH severity flag");
        }

        applyDecision(manifest, request.decision(), officer);
        reviewActionRepository.save(new ReviewAction(manifest, officer, request.decision(), request.justification()));

        return ManifestDetailResponse.from(entryManifestRepository.save(manifest));
    }

    private boolean hasUnresolvedHighSeverityFlag(EntryManifest manifest) {
        return manifest.getRiskFlags().stream()
                .anyMatch(f -> !f.isResolved() && f.getSeverity() == Severity.HIGH);
    }

    private void applyDecision(EntryManifest manifest, ReviewDecision decision, Officer officer) {
        switch (decision) {
            case CLEAR -> {
                resolveAllFlags(manifest, officer);
                manifest.setStatus(ManifestStatus.CLEARED);
            }
            case HOLD -> manifest.setStatus(ManifestStatus.HELD);
            case REQUEST_INFO -> {
                // Manifest stays FLAGGED — this is a request back to the filer, not a resolution.
            }
        }
    }

    private void resolveAllFlags(EntryManifest manifest, Officer officer) {
        for (RiskFlag flag : manifest.getRiskFlags()) {
            if (!flag.isResolved()) {
                flag.setResolved(true);
                flag.setResolvedBy(officer);
            }
        }
    }
}
