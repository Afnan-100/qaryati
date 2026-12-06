package ps.qaryati.geography.client;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class NominatimGeocodingClientTests {
    private final RestClient.Builder builder = RestClient.builder().baseUrl("https://example.org");
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final NominatimGeocodingClient client = new NominatimGeocodingClient(builder.build());

    @Test
    void cachesRepeatedQueries() {
        server.expect(requestTo("https://example.org/search?q=Sample&format=jsonv2&addressdetails=1&limit=1"))
                .andRespond(withSuccess("""
                        [{"lat":"31.50","lon":"35.10","display_name":"Sample village",
                          "address":{"state":"Sample district"}}]
                        """, MediaType.APPLICATION_JSON));

        var first = client.geocode("Sample").orElseThrow();
        assertEquals("Sample district", first.governorate());
        assertEquals(first, client.geocode("Sample").orElseThrow());
        server.verify();
    }

    @Test
    void translatesUpstreamFailure() {
        server.expect(requestTo("https://example.org/search?q=Sample&format=jsonv2&addressdetails=1&limit=1"))
                .andRespond(withServerError());
        assertEquals(HttpStatus.BAD_GATEWAY,
                assertThrows(ResponseStatusException.class, () -> client.geocode("Sample")).getStatusCode());
        server.verify();
    }

    @Test
    void translatesProviderTimeoutWithoutRetrying() {
        server.expect(requestTo("https://example.org/search?q=Sample&format=jsonv2&addressdetails=1&limit=1"))
                .andRespond(withException(new java.net.SocketTimeoutException("Read timed out")));
        assertEquals(HttpStatus.BAD_GATEWAY,
                assertThrows(ResponseStatusException.class, () -> client.geocode("Sample")).getStatusCode());
        server.verify();
    }

    @Test
    void translatesProviderRateLimitWithoutRetrying() {
        server.expect(requestTo("https://example.org/search?q=Sample&format=jsonv2&addressdetails=1&limit=1"))
                .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));
        assertEquals(HttpStatus.BAD_GATEWAY,
                assertThrows(ResponseStatusException.class, () -> client.geocode("Sample")).getStatusCode());
        server.verify();
    }

    @Test
    void rejectsCoordinatesOutsideValidRanges() {
        server.expect(requestTo("https://example.org/search?q=Sample&format=jsonv2&addressdetails=1&limit=1"))
                .andRespond(withSuccess("""
                        [{"lat":"91","lon":"35.10"}]
                        """, MediaType.APPLICATION_JSON));
        assertEquals(HttpStatus.BAD_GATEWAY,
                assertThrows(ResponseStatusException.class, () -> client.geocode("Sample")).getStatusCode());
        server.verify();
    }
}
