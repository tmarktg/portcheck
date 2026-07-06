package dev.marktruong.portcheck.screening;

import dev.marktruong.portcheck.domain.*;
import dev.marktruong.portcheck.repository.WatchlistCountryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OriginWatchlistRuleTest {

    @Mock
    private WatchlistCountryRepository watchlistCountryRepository;

    @InjectMocks
    private OriginWatchlistRule rule;

    @Test
    void noCandidateWhenCountryNotOnWatchlist() {
        when(watchlistCountryRepository.findByCountryAndActiveTrue("US")).thenReturn(Optional.empty());
        EntryManifest manifest = manifestWithLineItemFrom("US");

        assertThat(rule.evaluate(manifest)).isEmpty();
    }

    @Test
    void flagsLineItemFromWatchlistedCountry() {
        when(watchlistCountryRepository.findByCountryAndActiveTrue("CN"))
                .thenReturn(Optional.of(new WatchlistCountry("CN", "Elevated enforcement priority", true)));
        EntryManifest manifest = manifestWithLineItemFrom("CN");

        List<RiskFlagCandidate> candidates = rule.evaluate(manifest);

        assertThat(candidates).hasSize(1);
        assertThat(candidates.get(0).ruleId()).isEqualTo(OriginWatchlistRule.RULE_ID);
        assertThat(candidates.get(0).severity()).isEqualTo(Severity.MEDIUM);
    }

    @Test
    void deduplicatesRepeatedCountryAcrossLineItems() {
        when(watchlistCountryRepository.findByCountryAndActiveTrue("CN"))
                .thenReturn(Optional.of(new WatchlistCountry("CN", "Elevated enforcement priority", true)));
        Importer importer = new Importer("Pacific Rim Trading Ltd.", "98-7654321", "CN", BondStatus.ACTIVE);
        EntryManifest manifest = new EntryManifest(
                "E-2026-000099", importer, "2704", LocalDate.now(), BigDecimal.TEN, ManifestStatus.SCREENING);
        manifest.getLineItems().add(new LineItem(manifest, "6109.10.00", "shirts", 100, BigDecimal.TEN, "CN"));
        manifest.getLineItems().add(new LineItem(manifest, "8517.12.00", "phones", 10, BigDecimal.TEN, "CN"));

        List<RiskFlagCandidate> candidates = rule.evaluate(manifest);

        assertThat(candidates).hasSize(1);
        verify(watchlistCountryRepository, org.mockito.Mockito.times(1)).findByCountryAndActiveTrue("CN");
    }

    private EntryManifest manifestWithLineItemFrom(String country) {
        Importer importer = new Importer("Acme Import Co.", "12-3456789", "US", BondStatus.ACTIVE);
        EntryManifest manifest = new EntryManifest(
                "E-2026-000099", importer, "2704", LocalDate.now(), BigDecimal.TEN, ManifestStatus.SCREENING);
        manifest.getLineItems().add(new LineItem(manifest, "8471.30.01", "laptops", 10, BigDecimal.TEN, country));
        return manifest;
    }
}
