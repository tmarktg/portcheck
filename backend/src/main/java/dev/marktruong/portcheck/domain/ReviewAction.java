package dev.marktruong.portcheck.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

/**
 * Append-only audit record of an officer's decision on a manifest.
 * Never updated or deleted once written — the audit trail must be immutable.
 */
@Entity
@Table(name = "review_actions")
public class ReviewAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "manifest_id", nullable = false)
    private EntryManifest manifest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "officer_id", nullable = false)
    private Officer officer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReviewDecision decision;

    @Column(nullable = false, length = 1000)
    private String justification;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ReviewAction() {
    }

    public ReviewAction(EntryManifest manifest, Officer officer, ReviewDecision decision, String justification) {
        this.manifest = manifest;
        this.officer = officer;
        this.decision = decision;
        this.justification = justification;
    }

    public Long getId() {
        return id;
    }

    public EntryManifest getManifest() {
        return manifest;
    }

    public Officer getOfficer() {
        return officer;
    }

    public ReviewDecision getDecision() {
        return decision;
    }

    public String getJustification() {
        return justification;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
