package dev.marktruong.portcheck.soap;

import dev.marktruong.portcheck.api.dto.LineItemRequest;
import dev.marktruong.portcheck.api.dto.ManifestDetailResponse;
import dev.marktruong.portcheck.api.dto.ManifestFilingRequest;
import dev.marktruong.portcheck.service.ManifestService;
import dev.marktruong.portcheck.soap.gen.LineItem;
import dev.marktruong.portcheck.soap.gen.ManifestStatus;
import dev.marktruong.portcheck.soap.gen.SubmitManifestRequest;
import dev.marktruong.portcheck.soap.gen.SubmitManifestResponse;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import javax.xml.datatype.XMLGregorianCalendar;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.List;

/**
 * Thin adapter: maps the JAXB-generated SOAP request/response to the same
 * {@link ManifestFilingRequest}/{@link ManifestDetailResponse} DTOs the REST
 * controller uses, and delegates to the same {@link ManifestService} — no
 * business logic lives here, only XML-to-DTO translation.
 */
@Endpoint
public class ManifestFilingEndpoint {

    private static final String NAMESPACE = "http://portcheck.marktruong.dev/manifest-filing";

    private final ManifestService manifestService;

    public ManifestFilingEndpoint(ManifestService manifestService) {
        this.manifestService = manifestService;
    }

    @PayloadRoot(namespace = NAMESPACE, localPart = "SubmitManifestRequest")
    @ResponsePayload
    public SubmitManifestResponse submitManifest(@RequestPayload SubmitManifestRequest request) {
        ManifestDetailResponse manifest = manifestService.fileManifest(toFilingRequest(request));
        return toSoapResponse(manifest);
    }

    private ManifestFilingRequest toFilingRequest(SubmitManifestRequest request) {
        List<LineItemRequest> lineItems = request.getLineItems().stream()
                .map(this::toLineItemRequest)
                .toList();
        return new ManifestFilingRequest(
                request.getImporterEin(),
                request.getPortCode(),
                toLocalDate(request.getArrivalDate()),
                lineItems);
    }

    private LineItemRequest toLineItemRequest(LineItem lineItem) {
        return new LineItemRequest(
                lineItem.getHtsCode(),
                lineItem.getDescription(),
                lineItem.getQuantity().intValueExact(),
                lineItem.getDeclaredValue(),
                lineItem.getCountryOfOrigin());
    }

    private LocalDate toLocalDate(XMLGregorianCalendar calendar) {
        return LocalDate.of(calendar.getYear(), calendar.getMonth(), calendar.getDay());
    }

    private SubmitManifestResponse toSoapResponse(ManifestDetailResponse manifest) {
        SubmitManifestResponse response = new SubmitManifestResponse();
        response.setEntryNumber(manifest.entryNumber());
        response.setStatus(ManifestStatus.valueOf(manifest.status().name()));
        response.setDeclaredValue(manifest.declaredValue());
        response.setRiskFlagCount(BigInteger.valueOf(manifest.riskFlags().size()));
        return response;
    }
}
