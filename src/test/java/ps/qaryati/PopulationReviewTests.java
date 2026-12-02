package ps.qaryati;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
class PopulationReviewTests {

    @LocalServerPort int port;
    @Autowired JdbcTemplate jdbc;
    @MockitoBean JwtDecoder decoder;
    @MockitoBean ps.qaryati.geography.port.GeocodingPort geocoder;

    @Test
    void geocodingPersistsAndAuditsTheLocationAsTheEditor() throws Exception {
        when(decoder.decode("editor")).thenReturn(token("editor", "EDITOR"));
        when(geocoder.geocode("Sample")).thenReturn(java.util.Optional.of(
                new ps.qaryati.geography.geocoding.GeocodingResult(
                        new java.math.BigDecimal("31.50"), new java.math.BigDecimal("35.10"),
                        "Sample", "Sample location", "test-provider")));
        Long village = jdbc.queryForObject(
                "insert into village (current_name_ar) values ('Geocoding village') returning id", Long.class);
        String path = "/api/v1/villages/" + village + "/location";

        assertEquals(401, request("POST", path + "/geocode?query=Sample", null, null).statusCode());
        assertEquals(200, request("POST", path + "/geocode?query=Sample", "editor", null).statusCode());
        var location = request("GET", path, null, null);
        assertEquals(200, location.statusCode());
        assertTrue(location.body().contains("test-provider"));
        assertEquals(1L, jdbc.queryForObject("""
                select count(*) from audit_event
                where table_name = 'village_locations' and actor = 'editor'
                  and operation = 'INSERT' and after_data->>'village_id' = ?
                """, Long.class, village.toString()));
    }
    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void enforcesRolesAndAuditsChangesWithoutDiscardingConflictingEvidence() throws Exception {
        when(decoder.decode("editor")).thenReturn(token("editor", "EDITOR"));
        when(decoder.decode("reviewer")).thenReturn(token("reviewer", "REVIEWER"));
        when(decoder.decode("bad-token")).thenThrow(new BadJwtException("Invalid token"));

        Long village = jdbc.queryForObject(
                "insert into village (current_name_ar) values ('Test village') returning id", Long.class);
        String history = "/api/v1/villages/" + village + "/population";
        String sourcePath = "/api/v1/sources";
        String auditPath = "/api/v1/audit";

        assertEquals(401, request("POST", history, null, "{}").statusCode());
        assertEquals(401, request("POST", history, "bad-token", "{}").statusCode());
        assertEquals(403, request("GET", auditPath, "editor", null).statusCode());
        assertEquals(201, request("POST", sourcePath, "editor",
                "{\"title\":\"Census\",\"url\":\"https://example.org/census\"}").statusCode());
        Long source = jdbc.queryForObject("select id from source where title = 'Census'", Long.class);

        var missing = request("POST", history, "editor",
                "{\"population\":850,\"referenceYear\":2020}");
        assertEquals(201, missing.statusCode());
        assertTrue(missing.body().contains("\"missingSource\":true"));
        Long unsourced = jdbc.queryForObject(
                "select id from population_record where village_id = ? and source_id is null",
                Long.class, village);
        String unsourcedReview = history + "/" + unsourced + "/verification";
        assertEquals(403, request("PUT", unsourcedReview, "editor", null).statusCode());
        assertEquals(422, request("PUT", unsourcedReview, "reviewer", null).statusCode());

        var sourced = request("POST", history, "editor",
                "{\"population\":900,\"referenceYear\":2020,\"sourceId\":" + source + "}");
        assertEquals(201, sourced.statusCode());
        assertTrue(sourced.body().contains("\"conflictingValues\":true"));
        Long selected = jdbc.queryForObject(
                "select id from population_record where village_id = ? and source_id = ?",
                Long.class, village, source);
        assertEquals(200, request("PUT", history + "/" + selected + "/verification",
                "reviewer", null).statusCode());

        var publicHistory = request("GET", history, null, null);
        assertEquals(200, publicHistory.statusCode());
        assertTrue(publicHistory.body().contains("\"verified\":true"));
        assertTrue(publicHistory.body().contains("\"population\":850"));
        assertTrue(publicHistory.body().contains("https://example.org/census"));
        assertEquals(200, request("GET", auditPath, "reviewer", null).statusCode());
        assertEquals(1L, jdbc.queryForObject("""
                select count(*) from audit_event
                where table_name = 'population_record' and record_id = ?
                  and operation = 'UPDATE' and actor = 'reviewer'
                  and before_data->>'verified' = 'false' and after_data->>'verified' = 'true'
                """, Long.class, selected));
    }

    private Jwt token(String subject, String role) {
        return Jwt.withTokenValue(subject).header("alg", "RS256").subject(subject)
                .claim("roles", List.of(role)).build();
    }

    private HttpResponse<String> request(String method, String path, String token, String body)
            throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body));
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        if (body != null) {
            request.header("Content-Type", "application/json");
        }
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}
