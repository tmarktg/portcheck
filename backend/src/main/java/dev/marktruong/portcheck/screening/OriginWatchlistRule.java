package dev.marktruong.portcheck.screening;

import dev.marktruong.portcheck.domain.EntryManifest;
import dev.marktruong.portcheck.domain.LineItem;
import dev.marktruong.portcheck.domain.Severity;
import dev.marktruong.portcheck.domain.WatchlistCountry;
import dev.marktruong.portcheck.repository.WatchlistCountryRepository;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Flags manifests with a line item whose country of origin is on the
 * (database-driven) watch-config list.
 */
@Component
public class OriginWatchlistRule implements ScreeningRule {

    static final String RULE_ID = "ORIGIN_WATCHLIST";

    private final WatchlistCountryRepository watchlistCountryRepository;

    public OriginWatchlistRule(WatchlistCountryRepository watchlistCountryRepository) {
        this.watchlistCountryRepository = watchlistCountryRepository;
    }

    @Override
    public List<RiskFlagCandidate> evaluate(EntryManifest manifest) {
        Set<String> flaggedCountries = new LinkedHashSet<>();
        return manifest.getLineItems().stream()
                .map(LineItem::getCountryOfOrigin)
                .filter(flaggedCountries::add)
                .map(this::evaluateCountry)
                .flatMap(Optional::stream)
                .toList();
    }

    private Optional<RiskFlagCandidate> evaluateCountry(String country) {
        return watchlistCountryRepository.findByCountryAndActiveTrue(country)
                .map(this::toCandidate);
    }

    private RiskFlagCandidate toCandidate(WatchlistCountry watchlistCountry) {
        String reason = "Country of origin %s is on the active watch-config list: %s"
                .formatted(watchlistCountry.getCountry(), watchlistCountry.getReason());
        return new RiskFlagCandidate(RULE_ID, Severity.MEDIUM, reason);
    }
}
