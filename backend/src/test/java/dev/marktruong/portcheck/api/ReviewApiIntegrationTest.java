package dev.marktruong.portcheck.api;

import dev.marktruong.portcheck.api.dto.LoginResponse;
import dev.marktruong.portcheck.api.dto.ManifestDetailResponse;
import dev.marktruong.portcheck.domain.ManifestStatus;
import dev.marktruong.portcheck.domain.Severity;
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
 * Proves Project.md's Phase 3 acceptance bar end-to-end: an officer cannot
 * override a manifest with an unresolved HIGH severity flag, a supervisor
 * can. Each test files its own fresh manifest rather than relying on shared
 * seed data, so tests stay order-independent.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ReviewApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void officerCannotClearManifestWithUnresolvedHighSeverityFlag() {
        String entryNumber = fileHighSeverityManifest();
        String officerToken = login("jsmith", "portcheck-demo-2026");

        ResponseEntity<String> response = restTemplate.exchange(
                "/api/v1/manifests/" + entryNumber + "/decisions",
                org.springframework.http.HttpMethod.POST,
                decisionRequestEntity(officerToken),
                String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void supervisorCanClearManifestWithUnresolvedHighSeverityFlag() {
        String entryNumber = fileHighSeverityManifest();
        String supervisorToken = login("mgarcia", "portcheck-demo-2026");

        ResponseEntity<ManifestDetailResponse> response = restTemplate.exchange(
                "/api/v1/manifests/" + entryNumber + "/decisions",
                org.springframework.http.HttpMethod.POST,
                decisionRequestEntity(supervisorToken),
                ManifestDetailResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(ManifestStatus.CLEARED);
        assertThat(response.getBody().riskFlags()).allMatch(f -> f.resolved());
    }

    @Test
    void queueRequiresAuthentication() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/v1/queue", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void authenticatedOfficerCanViewQueue() {
        String officerToken = login("jsmith", "portcheck-demo-2026");
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(officerToken);

        ResponseEntity<String> response = restTemplate.exchange(
                "/api/v1/queue", org.springframework.http.HttpMethod.GET,
                new HttpEntity<>(headers), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    private String login(String username, String password) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String body = """
                {"username":"%s","password":"%s"}
                """.formatted(username, password);

        ResponseEntity<LoginResponse> response = restTemplate.postForEntity(
                "/api/v1/auth/login", new HttpEntity<>(body, headers), LoginResponse.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return response.getBody().token();
    }

    private String fileHighSeverityManifest() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String body = """
                {
                  "importerEin": "98-7654321", "portCode": "2704", "arrivalDate": "2026-07-06",
                  "lineItems": [
                    {"htsCode": "8517.12.00", "description": "Cellular phones", "quantity": 200, "declaredValue": 116000.00, "countryOfOrigin": "CN"}
                  ]
                }
                """;

        ResponseEntity<ManifestDetailResponse> response = restTemplate.postForEntity(
                "/api/v1/manifests", new HttpEntity<>(body, headers), ManifestDetailResponse.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        ManifestDetailResponse manifest = response.getBody();
        assertThat(manifest).isNotNull();
        assertThat(manifest.status()).isEqualTo(ManifestStatus.FLAGGED);
        assertThat(manifest.riskFlags()).anyMatch(f -> f.severity() == Severity.HIGH);
        return manifest.entryNumber();
    }

    private HttpEntity<String> decisionRequestEntity(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);
        String body = """
                {"decision":"CLEAR","justification":"integration test override attempt"}
                """;
        return new HttpEntity<>(body, headers);
    }
}
