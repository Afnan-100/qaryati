package ps.qaryati.geography.client;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import ps.qaryati.geography.geocoding.GeocodingResult;
import ps.qaryati.geography.port.GeocodingPort;
import tools.jackson.databind.JsonNode;
import static org.springframework.http.HttpStatus.BAD_GATEWAY;
import static org.springframework.http.HttpStatus.TOO_MANY_REQUESTS;

@Component
public class NominatimGeocodingClient implements GeocodingPort {
    private static final long REQUEST_INTERVAL = Duration.ofSeconds(1).toNanos();
    private static final long CACHE_TTL = Duration.ofHours(1).toNanos();
    private final LinkedHashMap<String, CacheEntry> cache = new LinkedHashMap<>(16, 0.75f, true);
    private final RestClient client;
    private Long lastRequest;

    public NominatimGeocodingClient(@Qualifier("nominatimRestClient") RestClient client) {
        this.client = client;
    }

    @Override
    public Optional<GeocodingResult> geocode(String query) {
        synchronized (cache) {
            long now = System.nanoTime();
            var entry = cache.get(query);
            if (entry != null && now - entry.createdAt() < CACHE_TTL) {
                return entry.result();
            }
            if (lastRequest != null && now - lastRequest < REQUEST_INTERVAL) {
                throw new ResponseStatusException(TOO_MANY_REQUESTS, "Wait before requesting another geocode");
            }
            lastRequest = now;
        }
        var result = request(query);
        synchronized (cache) {
            cache.put(query, new CacheEntry(System.nanoTime(), result));
            if (cache.size() > 256) {
                cache.pollFirstEntry();
            }
        }
        return result;
    }

    private Optional<GeocodingResult> request(String query) {
        try {
            JsonNode response = client.get().uri("/search?q={query}&format=jsonv2&addressdetails=1&limit=1", query)
                    .retrieve().body(JsonNode.class);
            if (response == null || !response.isArray()) {
                throw new ResponseStatusException(BAD_GATEWAY, "Geocoding provider returned an invalid response");
            }
            if (response.isEmpty()) {
                return Optional.empty();
            }
            JsonNode first = response.get(0);
            var latitude = new BigDecimal(first.path("lat").asText());
            var longitude = new BigDecimal(first.path("lon").asText());
            if (latitude.abs().compareTo(BigDecimal.valueOf(90)) > 0
                    || longitude.abs().compareTo(BigDecimal.valueOf(180)) > 0) {
                throw new ResponseStatusException(BAD_GATEWAY, "Geocoding provider returned invalid coordinates");
            }
            return Optional.of(new GeocodingResult(latitude, longitude,
                    governorate(first.path("address")), first.path("display_name").asText(query), "nominatim"));
        } catch (RestClientException | IllegalArgumentException ex) {
            throw new ResponseStatusException(BAD_GATEWAY, "Geocoding provider could not complete the request", ex);
        }
    }

    private String governorate(JsonNode address) {
        for (String field : new String[]{"state", "county", "region", "city"}) {
            String value = address.path(field).asText(null);
            if (value != null && !value.isBlank() && value.length() <= 100) {
                return value;
            }
        }
        return null;
    }

    private record CacheEntry(long createdAt, Optional<GeocodingResult> result) {}
}
