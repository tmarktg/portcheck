package dev.marktruong.portcheck.service;

import dev.marktruong.portcheck.api.dto.DecisionRequest;
import dev.marktruong.portcheck.api.dto.ManifestDetailResponse;
import dev.marktruong.portcheck.domain.*;
import dev.marktruong.portcheck.repository.EntryManifestRepository;
import dev.marktruong.portcheck.repository.OfficerRepository;
import dev.marktruong.portcheck.repository.ReviewActionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private EntryManifestRepository entryManifestRepository;

    @Mock
    private OfficerRepository officerRepository;

    @Mock
    private ReviewActionRepository reviewActionRepository;

    private ReviewService reviewService;

    private final Officer officer = new Officer("jsmith", "hash", OfficerRole.OFFICER);
    private final Officer supervisor = new Officer("mgarcia", "hash", OfficerRole.SUPERVISOR);

    private void setUp() {
        reviewService = new ReviewService(entryManifestRepository, officerRepository, reviewActionRepository);
    }

    private void stubSaveReturnsArgument() {
        when(entryManifestRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void officerCannotClearManifestWithUnresolvedHighSeverityFlag() {
        setUp();
        EntryManifest manifest = flaggedManifest(Severity.HIGH);
        when(entryManifestRepository.findByEntryNumber("E-2026-000002")).thenReturn(Optional.of(manifest));
        when(officerRepository.findByUsername("jsmith")).thenReturn(Optional.of(officer));

        assertThatThrownBy(() -> reviewService.recordDecision(
                "E-2026-000002", new DecisionRequest(ReviewDecision.CLEAR, "trying to override"), "jsmith"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void supervisorCanClearManifestWithUnresolvedHighSeverityFlag() {
        setUp();
        stubSaveReturnsArgument();
        EntryManifest manifest = flaggedManifest(Severity.HIGH);
        when(entryManifestRepository.findByEntryNumber("E-2026-000002")).thenReturn(Optional.of(manifest));
        when(officerRepository.findByUsername("mgarcia")).thenReturn(Optional.of(supervisor));

        ManifestDetailResponse result = reviewService.recordDecision(
                "E-2026-000002", new DecisionRequest(ReviewDecision.CLEAR, "reviewed and cleared"), "mgarcia");

        assertThat(result.status()).isEqualTo(ManifestStatus.CLEARED);
        assertThat(manifest.getRiskFlags()).allMatch(RiskFlag::isResolved);
    }

    @Test
    void officerCanClearManifestWithOnlyMediumSeverityFlags() {
        setUp();
        stubSaveReturnsArgument();
        EntryManifest manifest = flaggedManifest(Severity.MEDIUM);
        when(entryManifestRepository.findByEntryNumber("E-2026-000002")).thenReturn(Optional.of(manifest));
        when(officerRepository.findByUsername("jsmith")).thenReturn(Optional.of(officer));

        ManifestDetailResponse result = reviewService.recordDecision(
                "E-2026-000002", new DecisionRequest(ReviewDecision.CLEAR, "reviewed and cleared"), "jsmith");

        assertThat(result.status()).isEqualTo(ManifestStatus.CLEARED);
    }

    @Test
    void holdSetsHeldStatusWithoutResolvingFlags() {
        setUp();
        stubSaveReturnsArgument();
        EntryManifest manifest = flaggedManifest(Severity.MEDIUM);
        when(entryManifestRepository.findByEntryNumber("E-2026-000002")).thenReturn(Optional.of(manifest));
        when(officerRepository.findByUsername("jsmith")).thenReturn(Optional.of(officer));

        ManifestDetailResponse result = reviewService.recordDecision(
                "E-2026-000002", new DecisionRequest(ReviewDecision.HOLD, "needs more review"), "jsmith");

        assertThat(result.status()).isEqualTo(ManifestStatus.HELD);
        assertThat(manifest.getRiskFlags()).noneMatch(RiskFlag::isResolved);
    }

    @Test
    void requestInfoLeavesManifestFlagged() {
        setUp();
        stubSaveReturnsArgument();
        EntryManifest manifest = flaggedManifest(Severity.MEDIUM);
        when(entryManifestRepository.findByEntryNumber("E-2026-000002")).thenReturn(Optional.of(manifest));
        when(officerRepository.findByUsername("jsmith")).thenReturn(Optional.of(officer));

        ManifestDetailResponse result = reviewService.recordDecision(
                "E-2026-000002", new DecisionRequest(ReviewDecision.REQUEST_INFO, "need more docs"), "jsmith");

        assertThat(result.status()).isEqualTo(ManifestStatus.FLAGGED);
    }

    @Test
    void decisionOnNonFlaggedManifestIsRejected() {
        setUp();
        EntryManifest manifest = new EntryManifest("E-2026-000001", importer(), "2704", LocalDate.now(),
                BigDecimal.TEN, ManifestStatus.CLEARED);
        when(entryManifestRepository.findByEntryNumber("E-2026-000001")).thenReturn(Optional.of(manifest));

        assertThatThrownBy(() -> reviewService.recordDecision(
                "E-2026-000001", new DecisionRequest(ReviewDecision.CLEAR, "x"), "jsmith"))
                .isInstanceOf(ManifestNotAwaitingDecisionException.class);
    }

    @Test
    void unknownEntryNumberThrowsManifestNotFound() {
        setUp();
        when(entryManifestRepository.findByEntryNumber("E-2026-999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reviewService.recordDecision(
                "E-2026-999999", new DecisionRequest(ReviewDecision.CLEAR, "x"), "jsmith"))
                .isInstanceOf(ManifestNotFoundException.class);
    }

    private EntryManifest flaggedManifest(Severity severity) {
        EntryManifest manifest = new EntryManifest("E-2026-000002", importer(), "2704", LocalDate.now(),
                BigDecimal.TEN, ManifestStatus.FLAGGED);
        manifest.getRiskFlags().add(new RiskFlag(manifest, "TEST_RULE", severity, "test reason"));
        return manifest;
    }

    private Importer importer() {
        return new Importer("Pacific Rim Trading Ltd.", "98-7654321", "CN", BondStatus.ACTIVE);
    }
}
