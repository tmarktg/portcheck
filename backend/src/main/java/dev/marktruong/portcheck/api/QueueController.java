package dev.marktruong.portcheck.api;

import dev.marktruong.portcheck.api.dto.QueueItemResponse;
import dev.marktruong.portcheck.service.ReviewService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/queue")
public class QueueController {

    private final ReviewService reviewService;

    public QueueController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /**
     * No sort is applied via Pageable — the underlying queue query already
     * defines the severity/age ordering, and Spring Data would otherwise
     * append a second (conflicting) ORDER BY clause.
     */
    @GetMapping
    public Page<QueueItemResponse> getQueue(@PageableDefault(size = 20) Pageable pageable) {
        return reviewService.getQueue(pageable);
    }
}
