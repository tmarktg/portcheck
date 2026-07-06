package dev.marktruong.portcheck.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "watchlist_countries")
public class WatchlistCountry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 2)
    private String country;

    @Column(nullable = false)
    private String reason;

    @Column(nullable = false)
    private boolean active = true;

    protected WatchlistCountry() {
    }

    public WatchlistCountry(String country, String reason, boolean active) {
        this.country = country;
        this.reason = reason;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getCountry() {
        return country;
    }

    public String getReason() {
        return reason;
    }

    public boolean isActive() {
        return active;
    }
}
