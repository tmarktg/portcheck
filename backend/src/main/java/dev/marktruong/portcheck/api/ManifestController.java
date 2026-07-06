package dev.marktruong.portcheck.api;

import dev.marktruong.portcheck.api.dto.DecisionRequest;
import dev.marktruong.portcheck.api.dto.ManifestDetailResponse;
import dev.marktruong.portcheck.api.dto.ManifestFilingRequest;
import dev.marktruong.portcheck.api.dto.ManifestSummaryResponse;
import dev.marktruong.portcheck.domain.ManifestStatus;
import dev.marktruong.portcheck.service.ManifestService;
import dev.marktruong.portcheck.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/manifests")
public class ManifestController {

    private final ManifestService manifestService;
    private final ReviewService reviewService;

    public ManifestController(ManifestService manifestService, ReviewService reviewService) {
        this.manifestService = manifestService;
        this.reviewService = reviewService;
    }

    @PostMapping
    public ResponseEntity<ManifestDetailResponse> fileManifest(@Valid @RequestBody ManifestFilingRequest request) {
        ManifestDetailResponse manifest = manifestService.fileManifest(request);
        URI location = URI.create("/api/v1/manifests/" + manifest.entryNumber());
        return ResponseEntity.created(location).body(manifest);
    }

    @GetMapping
    public Page<ManifestSummaryResponse> listManifests(
            @RequestParam(required = false) ManifestStatus status,
            @RequestParam(required = false) String portCode,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return manifestService.listManifests(status, portCode, pageable);
    }

    @GetMapping("/{entryNumber}")
    public ManifestDetailResponse getManifest(@PathVariable String entryNumber) {
        return manifestService.getByEntryNumber(entryNumber);
    }

    @PostMapping("/{entryNumber}/decisions")
    public ManifestDetailResponse recordDecision(@PathVariable String entryNumber,
                                                  @Valid @RequestBody DecisionRequest request,
                                                  Authentication authentication) {
        return reviewService.recordDecision(entryNumber, request, authentication.getName());
    }
}
