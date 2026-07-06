package dev.marktruong.portcheck.api;

import dev.marktruong.portcheck.api.dto.ManifestDetailResponse;
import dev.marktruong.portcheck.domain.ManifestStatus;
import dev.marktruong.portcheck.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end: files a manifest against the real Flyway-migrated schema
 * (seeded importer from V2), confirms the screening engine generates flags,
 * and that the manifest is retrievable by its generated entry number.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ManifestApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void filingManifestGeneratesRiskFlagsAndIsRetrievableByEntryNumber() {
        ResponseEntity<ManifestDetailResponse> postResponse = restTemplate.postForEntity(
                "/api/v1/manifests", requestEntity(watchlistedPhoneManifestJson()), ManifestDetailResponse.class);

        assertThat(postResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        ManifestDetailResponse created = postResponse.getBody();
        assertThat(created).isNotNull();
        assertThat(created.status()).isEqualTo(ManifestStatus.FLAGGED);
        assertThat(created.riskFlags()).hasSizeGreaterThanOrEqualTo(2);

        ResponseEntity<ManifestDetailResponse> getResponse = restTemplate.getForEntity(
                "/api/v1/manifests/" + created.entryNumber(), ManifestDetailResponse.class);

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody().riskFlags()).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    void filingManifestForUnknownImporterReturns404() {
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/v1/manifests", requestEntity(unknownImporterManifestJson()), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    private HttpEntity<String> requestEntity(String body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(body, headers);
    }

    private String watchlistedPhoneManifestJson() {
        return """
                {
                  "importerEin": "98-7654321",
                  "portCode": "2704",
                  "arrivalDate": "2026-07-06",
                  "lineItems": [
                    {"htsCode": "8517.12.00", "description": "Cellular phones", "quantity": 200, "declaredValue": 116000.00, "countryOfOrigin": "CN"}
                  ]
                }
                """;
    }

    private String unknownImporterManifestJson() {
        return """
                {
                  "importerEin": "00-0000000",
                  "portCode": "2704",
                  "arrivalDate": "2026-07-06",
                  "lineItems": [
                    {"htsCode": "8517.12.00", "description": "Cellular phones", "quantity": 1, "declaredValue": 100.00, "countryOfOrigin": "US"}
                  ]
                }
                """;
    }
}
