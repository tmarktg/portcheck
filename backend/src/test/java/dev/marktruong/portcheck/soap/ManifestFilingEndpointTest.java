package dev.marktruong.portcheck.soap;

import dev.marktruong.portcheck.support.AbstractIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.ws.test.server.MockWebServiceClient;
import org.springframework.xml.transform.StringSource;

import javax.xml.transform.Source;
import java.util.Map;

import static org.springframework.ws.test.server.RequestCreators.withPayload;
import static org.springframework.ws.test.server.ResponseMatchers.clientOrSenderFault;
import static org.springframework.ws.test.server.ResponseMatchers.noFault;
import static org.springframework.ws.test.server.ResponseMatchers.xpath;

/**
 * The "SOAP endpoint test" Project.md's testing NFR calls out — proves the
 * contract-first endpoint works over real XML, not just as a plain method call.
 */
@SpringBootTest
class ManifestFilingEndpointTest extends AbstractIntegrationTest {

    private static final String NAMESPACE = "http://portcheck.marktruong.dev/manifest-filing";
    private static final Map<String, String> NAMESPACES = Map.of("man", NAMESPACE);

    @Autowired
    private ApplicationContext applicationContext;

    private MockWebServiceClient mockClient;

    @BeforeEach
    void setUp() {
        mockClient = MockWebServiceClient.createClient(applicationContext);
    }

    @Test
    void filesManifestAndReturnsFlaggedStatusWithRiskFlags() throws Exception {
        Source request = new StringSource("""
                <man:SubmitManifestRequest xmlns:man="%s">
                    <man:importerEin>98-7654321</man:importerEin>
                    <man:portCode>2704</man:portCode>
                    <man:arrivalDate>2026-07-06</man:arrivalDate>
                    <man:lineItems>
                        <man:htsCode>8517.12.00</man:htsCode>
                        <man:description>Cellular phones</man:description>
                        <man:quantity>200</man:quantity>
                        <man:declaredValue>116000.00</man:declaredValue>
                        <man:countryOfOrigin>CN</man:countryOfOrigin>
                    </man:lineItems>
                </man:SubmitManifestRequest>
                """.formatted(NAMESPACE));

        mockClient.sendRequest(withPayload(request))
                .andExpect(noFault())
                .andExpect(xpath("//man:status", NAMESPACES).evaluatesTo("FLAGGED"))
                .andExpect(xpath("//man:riskFlagCount", NAMESPACES).evaluatesTo(2))
                .andExpect(xpath("//man:entryNumber", NAMESPACES).exists());
    }

    @Test
    void unknownImporterProducesClientFault() throws Exception {
        Source request = new StringSource("""
                <man:SubmitManifestRequest xmlns:man="%s">
                    <man:importerEin>00-0000000</man:importerEin>
                    <man:portCode>2704</man:portCode>
                    <man:arrivalDate>2026-07-06</man:arrivalDate>
                    <man:lineItems>
                        <man:htsCode>8517.12.00</man:htsCode>
                        <man:description>Cellular phones</man:description>
                        <man:quantity>1</man:quantity>
                        <man:declaredValue>100.00</man:declaredValue>
                        <man:countryOfOrigin>US</man:countryOfOrigin>
                    </man:lineItems>
                </man:SubmitManifestRequest>
                """.formatted(NAMESPACE));

        mockClient.sendRequest(withPayload(request))
                .andExpect(clientOrSenderFault());
    }

    @Test
    void malformedTariffCodeFailsSchemaValidation() throws Exception {
        Source request = new StringSource("""
                <man:SubmitManifestRequest xmlns:man="%s">
                    <man:importerEin>98-7654321</man:importerEin>
                    <man:portCode>2704</man:portCode>
                    <man:arrivalDate>2026-07-06</man:arrivalDate>
                    <man:lineItems>
                        <man:htsCode>not-a-tariff-code</man:htsCode>
                        <man:description>Cellular phones</man:description>
                        <man:quantity>1</man:quantity>
                        <man:declaredValue>100.00</man:declaredValue>
                        <man:countryOfOrigin>US</man:countryOfOrigin>
                    </man:lineItems>
                </man:SubmitManifestRequest>
                """.formatted(NAMESPACE));

        mockClient.sendRequest(withPayload(request))
                .andExpect(clientOrSenderFault());
    }
}
