package ps.qaryati.geography.client;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import ps.qaryati.geography.geocoding.GeocodingResult;
import ps.qaryati.geography.port.GeocodingPort;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Optional;

@Component
public class NominatimGeocodingClient implements GeocodingPort {

    private final RestClient restClient;
    private final String baseUrl;
    private final String providerName;

    public NominatimGeocodingClient(
            RestClient.Builder restClientBuilder,
            @Value("${geocoding.base-url:https://nominatim.openstreetmap.org}") String baseUrl,
            @Value("${geocoding.provider:nominatim}") String providerName
    ) {
        this.baseUrl = baseUrl;
        this.providerName = providerName;
        this.restClient = restClientBuilder
                .defaultHeader(HttpHeaders.USER_AGENT, "QaryatiPlatform/1.0 (contact@qaryati.ps)")
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Override
    public Optional<GeocodingResult> geocode(String query) {
        if (query == null || query.isBlank()) {
            return Optional.empty();
        }

        URI uri = UriComponentsBuilder.fromUriString(baseUrl)
                .path("/search")
                .queryParam("q", query.trim())
                .queryParam("format", "jsonv2")
                .queryParam("addressdetails", 1)
                .queryParam("limit", 1)
                .build()
                .toUri();

        JsonNode[] response = restClient.get()
                .uri(uri)
                .retrieve()
                .body(JsonNode[].class);

        if (response == null || response.length == 0) {
            return Optional.empty();
        }

        JsonNode first = response[0];
        JsonNode latNode = first.path("lat");
        JsonNode lonNode = first.path("lon");
        if (latNode.isMissingNode() || lonNode.isMissingNode()) {
            return Optional.empty();
        }

        BigDecimal latitude = new BigDecimal(latNode.asText());
        BigDecimal longitude = new BigDecimal(lonNode.asText());
        String displayName = first.path("display_name").asText(query.trim());
        String governorate = extractGovernorate(first.path("address"));

        return Optional.of(new GeocodingResult(
                latitude,
                longitude,
                governorate,
                displayName,
                providerName
        ));
    }

    private String extractGovernorate(JsonNode address) {
        if (address == null || address.isMissingNode()) {
            return null;
        }
        for (String field : new String[]{"state", "county", "region", "city"}) {
            String value = address.path(field).asText(null);
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}