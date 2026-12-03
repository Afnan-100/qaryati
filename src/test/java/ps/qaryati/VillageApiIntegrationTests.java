package ps.qaryati;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import ps.qaryati.shared.config.DataSeeder;
import ps.qaryati.village.repository.VillageRepository;
import tools.jackson.databind.json.JsonMapper;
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
class VillageApiIntegrationTests {

    @LocalServerPort int port;
    @Autowired JdbcTemplate jdbc;
    @Autowired TransactionTemplate transactions;
    @Autowired VillageRepository villageRepository;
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
    private final JsonMapper json = JsonMapper.builder().build();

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

    @Test
    void managesVillageIdentityAndNamesWithReviewerOnlyDeletion() throws Exception {
        authenticateEditors();
        String villages = "/api/v1/villages";
        assertEquals(400, request("POST", villages, "editor", "{}").statusCode());
        var created = request("POST", villages, "editor",
                """
                {"nameAr":"قرية اختبار الهوية","nameEn":"IdentityFixture","governorate":"Test District"}
                """);
        assertEquals(201, created.statusCode(), created.body());
        long id = json.readTree(created.body()).path("id").asLong();
        assertTrue(id > 0);
        String village = villages + "/" + id;
        assertEquals(200, request("GET", village, null, null).statusCode());

        var search = request("GET", villages + "?q=IdentityFixture&sort=id,desc&size=1", null, null);
        assertEquals(200, search.statusCode(), search.body());
        assertTrue(search.body().contains("IdentityFixture"));

        assertEquals(403, request("PUT", village, "editor", "{\"status\":\"PUBLISHED\"}").statusCode());
        assertEquals(200, request("PUT", village, "reviewer", "{\"status\":\"PUBLISHED\"}").statusCode());

        var name = request("POST", village + "/names", "editor",
                "{\"name\":\"Historic alias\",\"nameType\":\"FORMER\",\"language\":\"en\"}");
        assertEquals(201, name.statusCode(), name.body());
        long nameId = json.readTree(name.body()).path("id").asLong();
        assertTrue(nameId > 0);
        assertTrue(request("GET", village + "/names", null, null).body().contains("Historic alias"));
        assertEquals(403, request("DELETE", village + "/names/" + nameId, "editor", null).statusCode());
        assertEquals(204, request("DELETE", village + "/names/" + nameId, "reviewer", null).statusCode());
        assertEquals(204, request("DELETE", village, "reviewer", null).statusCode());
        assertEquals(404, request("GET", village, null, null).statusCode());
    }

    @Test
    void storesHistoricalOverviewAndEventsWithSourcesAndAuditsTheEditor() throws Exception {
        authenticateEditors();
        long id = createVillage("History fixture");
        long source = createSource("Historical archive");
        String history = "/api/v1/villages/" + id + "/history";

        var empty = request("GET", history, null, null);
        assertEquals(200, empty.statusCode(), empty.body());
        assertEquals(0, json.readTree(empty.body()).path("events").size());
        assertEquals(401, request("PUT", history, null, "{\"overview\":\"Test\"}").statusCode());
        assertEquals(403, request("PUT", history, "viewer", "{\"overview\":\"Test\"}").statusCode());
        assertEquals(400, request("PUT", history, "editor", "{\"overview\":\" \"}").statusCode());
        assertEquals(404, request("PUT", history, "editor",
                "{\"overview\":\"Test\",\"sourceId\":9223372036854775807}").statusCode());

        assertEquals(200, request("PUT", history, "editor",
                "{\"overview\":\"First overview\",\"sourceId\":" + source + "}").statusCode());
        assertEquals(200, request("PUT", history, "editor",
                "{\"overview\":\"Revised overview\",\"sourceId\":" + source + "}").statusCode());
        assertEquals(201, request("POST", history + "/events", "editor",
                "{\"title\":\"Settlement recorded\",\"eventYear\":1920,\"sourceId\":" + source + "}")
                .statusCode());
        var saved = request("GET", history, null, null);
        assertEquals(200, saved.statusCode(), saved.body());
        var body = json.readTree(saved.body());
        assertEquals("Revised overview", body.path("overview").asText());
        assertEquals(source, body.path("overviewSourceId").asLong());
        assertEquals(1920, body.path("events").get(0).path("eventYear").asInt());
        assertEquals(source, body.path("events").get(0).path("sourceId").asLong());
        assertEquals(3L, jdbc.queryForObject("""
                select count(*) from village_history_audit
                where village_id = ? and changed_by = 'editor' and changed_at is not null
                """, Long.class, id));
    }

    @Test
    void validatesAndPublishesLandmarksAndHeritageWithSources() throws Exception {
        authenticateEditors();
        long id = createVillage("Cultural fixture");
        long source = createSource("Cultural archive");
        for (String endpoint : List.of("landmarks", "heritage")) {
            String path = "/api/v1/villages/" + id + "/" + endpoint;
            assertEquals(400, request("POST", path, "editor", "{\"name\":\"Incomplete\"}").statusCode());
            String payload = "{\"name\":\"Stone feature\",\"type\":\"TRADITIONAL\",\"sourceId\":" + source + "}";
            assertEquals(403, request("POST", path, "viewer", payload).statusCode());
            assertEquals(201, request("POST", path, "editor", payload).statusCode());
            var listed = request("GET", path, null, null);
            assertEquals(200, listed.statusCode(), listed.body());
            var feature = json.readTree(listed.body()).get(0);
            assertEquals("Stone feature", feature.path("name").asText());
            assertEquals(source, feature.path("sourceId").asLong());
            assertEquals(404, request("GET", "/api/v1/villages/9223372036854775807/" + endpoint,
                    null, null).statusCode());
        }
        assertEquals(2L, jdbc.queryForObject("""
                select count(*) from village_history_audit
                where village_id = ? and changed_by = 'editor'
                  and action in ('LANDMARK_CREATED', 'HERITAGE_CREATED')
                """, Long.class, id));
    }

    @Test
    void geocodingFailureKeepsExistingLocation() throws Exception {
        authenticateEditors();
        long id = createVillage("Location failure fixture");
        jdbc.update("""
                insert into village_locations (village_id, latitude, longitude, location_description)
                values (?, 31.5, 35.1, 'Original location')
                """, id);
        when(geocoder.geocode("Unavailable")).thenThrow(new ResponseStatusException(
                HttpStatus.BAD_GATEWAY, "Geocoding provider unavailable"));
        when(geocoder.geocode("Missing")).thenReturn(Optional.empty());
        String path = "/api/v1/villages/" + id + "/location";

        assertEquals(502, request("POST", path + "/geocode?query=Unavailable", "editor", null).statusCode());
        assertEquals(404, request("POST", path + "/geocode?query=Missing", "editor", null).statusCode());
        assertEquals(400, request("POST", path + "/geocode?query=%20", "editor", null).statusCode());
        assertTrue(request("GET", path, null, null).body().contains("Original location"));
        assertEquals(0L, jdbc.queryForObject("""
                select count(*) from audit_event where table_name = 'village_locations'
                and operation = 'UPDATE' and after_data->>'village_id' = ?
                """, Long.class, Long.toString(id)));
    }

    @Test
    void validatesPopulationAndSupportsPublicSourceLookup() throws Exception {
        authenticateEditors();
        long id = createVillage("Population validation fixture");
        long source = createSource("Public population source");
        String path = "/api/v1/villages/" + id + "/population";
        assertEquals(400, request("POST", path, "editor",
                "{\"population\":-1,\"referenceYear\":2020}").statusCode());
        assertEquals(404, request("POST", path, "editor",
                "{\"population\":1,\"referenceYear\":2020,\"sourceId\":9223372036854775807}").statusCode());
        var lookup = request("GET", "/api/v1/sources/" + source, null, null);
        assertEquals(200, lookup.statusCode(), lookup.body());
        assertEquals("Public population source", json.readTree(lookup.body()).path("title").asText());
        assertEquals(404, request("GET", "/api/v1/sources/9223372036854775807", null, null).statusCode());
    }

    @Test
    void replacingVerifiedPopulationPreservesBothObservations() throws Exception {
        authenticateEditors();
        long village = createVillage("Population selection fixture");
        long firstSource = createSource("First census");
        long secondSource = createSource("Second census");
        String path = "/api/v1/villages/" + village + "/population";

        var first = request("POST", path, "editor",
                "{\"population\":800,\"referenceYear\":2020,\"sourceId\":" + firstSource + "}");
        var second = request("POST", path, "editor",
                "{\"population\":850,\"referenceYear\":2020,\"sourceId\":" + secondSource + "}");
        assertEquals(201, first.statusCode(), first.body());
        assertEquals(201, second.statusCode(), second.body());
        long firstId = json.readTree(first.body()).path("id").asLong();
        long secondId = json.readTree(second.body()).path("id").asLong();
        assertEquals(200, request("PUT", path + "/" + firstId + "/verification", "reviewer", null).statusCode());
        var replacement = request("PUT", path + "/" + secondId + "/verification", "reviewer", null);
        assertEquals(200, replacement.statusCode(), replacement.body());

        assertEquals(List.of(800L, 850L), jdbc.queryForList("""
                select population from population_record
                where village_id = ? and reference_year = 2020 order by population
                """, Long.class, village));
        assertEquals(List.of(secondId), jdbc.queryForList("""
                select id from population_record
                where village_id = ? and reference_year = 2020 and verified
                """, Long.class, village));
    }

    @Test
    void refreshingLocationKeepsManuallyEnteredDetails() throws Exception {
        authenticateEditors();
        long village = createVillage("Location refresh fixture");
        jdbc.update("""
                insert into village_locations
                    (village_id, latitude, longitude, governorate, nearby_places, elevation_m, area_km2)
                values (?, 31.5, 35.1, 'Existing district', 'Nearby town', 720, 12.50)
                """, village);
        when(geocoder.geocode("Refresh")).thenReturn(Optional.of(
                new ps.qaryati.geography.geocoding.GeocodingResult(
                        new java.math.BigDecimal("31.75"), new java.math.BigDecimal("35.25"),
                        null, "Updated location", "test-provider")));
        String path = "/api/v1/villages/" + village + "/location";
        var updated = request("POST", path + "/geocode?query=Refresh", "editor", null);
        assertEquals(200, updated.statusCode(), updated.body());

        var row = jdbc.queryForMap("""
                select latitude, longitude, governorate, nearby_places, elevation_m, area_km2
                from village_locations where village_id = ?
                """, village);
        assertEquals(0, new java.math.BigDecimal("31.75").compareTo((java.math.BigDecimal) row.get("latitude")));
        assertEquals(0, new java.math.BigDecimal("35.25").compareTo((java.math.BigDecimal) row.get("longitude")));
        assertEquals("Existing district", row.get("governorate"));
        assertEquals("Nearby town", row.get("nearby_places"));
        assertEquals(720, row.get("elevation_m"));
        assertEquals(new java.math.BigDecimal("12.50"), row.get("area_km2"));
        assertEquals(1L, jdbc.queryForObject("""
                select count(*) from audit_event where table_name = 'village_locations'
                and operation = 'UPDATE' and actor = 'editor' and after_data->>'village_id' = ?
                """, Long.class, Long.toString(village)));
    }

    @Test
    void failedTransactionRollsBackVillageUpdateAndAuditEvent() {
        long village = createVillage("Before rollback");
        var failure = new IllegalStateException("Failure after audit write");

        assertSame(failure, assertThrows(IllegalStateException.class, () ->
                transactions.executeWithoutResult(status -> {
                    jdbc.update("update village set current_name_ar = ? where id = ?", "After rollback", village);
                    assertEquals("After rollback", villageName(village));
                    assertEquals(1L, villageUpdateCount(village));
                    throw failure;
                })));
        assertEquals("Before rollback", villageName(village));
        assertEquals(0L, villageUpdateCount(village));
    }

    private String villageName(long village) {
        return jdbc.queryForObject("select current_name_ar from village where id = ?", String.class, village);
    }

    private long villageUpdateCount(long village) {
        return jdbc.queryForObject("""
                select count(*) from audit_event
                where table_name = 'village' and record_id = ? and operation = 'UPDATE'
                """, Long.class, village);
    }


    @Test
    void storesCommunityItemsWithSourcesAndAudit() throws Exception {
        authenticateEditors();
        long village = createVillage("Community fixture");
        long source = createSource("Community fixture source");
        String path = "/api/v1/villages/" + village + "/community";
        String payload = """
                {"category":"AGRICULTURE","name":"Olives","sourceId":%d}
                """.formatted(source);
        assertEquals(401, request("POST", path, null, payload).statusCode());
        assertEquals(403, request("POST", path, "viewer", payload).statusCode());
        assertEquals(400, request("POST", path, "editor",
                "{\"category\":\"AGRICULTURE\",\"name\":\" \"}").statusCode());
        assertEquals(400, request("GET", path + "?category=UNKNOWN", null, null).statusCode());
        assertEquals(404, request("POST", path, "editor",
                payload.replace(Long.toString(source), "9223372036854775807")).statusCode());

        var created = request("POST", path, "editor", payload);
        assertEquals(201, created.statusCode(), created.body());
        long item = json.readTree(created.body()).path("id").asLong();
        assertTrue(item > 0);
        assertEquals(201, request("POST", path, "editor",
                "{\"category\":\"FACILITY\",\"name\":\"School\"}").statusCode());

        var listed = request("GET", path + "?category=AGRICULTURE", null, null);
        assertEquals(200, listed.statusCode(), listed.body());
        var items = json.readTree(listed.body());
        assertEquals(1, items.size());
        assertEquals("Olives", items.get(0).path("name").asText());
        assertEquals(source, items.get(0).path("sourceId").asLong());
        assertEquals(2, json.readTree(request("GET", path, null, null).body()).size());
        assertEquals(1L, jdbc.queryForObject("""
                select count(*) from audit_event
                where table_name = 'village_community_item' and record_id = ?
                  and operation = 'INSERT' and actor = 'editor' and source_id = ?
                """, Long.class, item, source));
    }


    @ParameterizedTest
    @ValueSource(strings = {"", "/names", "/population", "/history", "/landmarks",
            "/heritage", "/location", "/community"})
    void missingVillageReadsReturnNotFound(String suffix) throws Exception {
        var response = request("GET", "/api/v1/villages/9223372036854775807" + suffix, null, null);
        assertEquals(404, response.statusCode(), response.body());
    }

    @ParameterizedTest
    @CsvSource({
            "POST,/api/v1/villages",
            "PUT,/api/v1/villages/1",
            "DELETE,/api/v1/villages/1",
            "POST,/api/v1/villages/1/names",
            "DELETE,/api/v1/villages/1/names/1",
            "POST,/api/v1/villages/1/population",
            "PUT,/api/v1/villages/1/population/1/verification",
            "POST,/api/v1/sources",
            "POST,/api/v1/villages/1/location/geocode?query=Battir",
            "PUT,/api/v1/villages/1/history",
            "POST,/api/v1/villages/1/history/events",
            "POST,/api/v1/villages/1/landmarks",
            "POST,/api/v1/villages/1/heritage",
            "POST,/api/v1/villages/1/community",
            "GET,/api/v1/audit"
    })
    void protectedEndpointsRejectAnonymousAndViewer(String method, String path) throws Exception {
        when(decoder.decode("viewer")).thenReturn(token("viewer", "VIEWER"));
        assertEquals(401, request(method, path, null, null).statusCode(), method + " " + path);
        assertEquals(403, request(method, path, "viewer", null).statusCode(), method + " " + path);
    }

    @ParameterizedTest
    @CsvSource({"Nablus,155545,164758", "Ramallah,38660,41246", "Hebron,199319,215571",
            "Bethlehem,28343,30233", "Jericho,20726,21891"})
    void startupSeedLoadsSourcedCityDetailsWithoutDuplicates(String city, long first, long second) {
        transactions.executeWithoutResult(status -> {
            status.setRollbackOnly();
            long village = jdbc.queryForObject("""
                    insert into village (current_name_ar, current_name_en, latitude, longitude)
                    values (?, ?, 31.5, 35.1) returning id
                    """, Long.class, city, city);
            var seeder = new DataSeeder(villageRepository, jdbc);
            seeder.run();
            seeder.run();

            assertEquals(List.of(first, second), jdbc.queryForList("""
                    select p.population from population_record p join source s on s.id = p.source_id
                    where p.village_id = ? and s.url like 'https://microdata.pcbs.gov.ps/%'
                    order by p.reference_year
                    """, Long.class, village));
            for (String table : List.of("village_name", "village_locations", "village_history",
                    "village_historical_event", "village_landmark", "village_heritage_item",
                    "village_community_item")) {
                assertEquals(1L, jdbc.queryForObject(
                        "select count(*) from " + table + " where village_id = ?", Long.class, village), table);
            }
            assertEquals(1L, jdbc.queryForObject("""
                    select count(*) from village_community_item i join source s on s.id = i.source_id
                    where i.village_id = ? and s.url like 'https://%'
                    """, Long.class, village));
            assertEquals(6L, jdbc.queryForObject("""
                    select count(*) from village_community_item i join village v on v.id = i.village_id
                    join source s on s.id = i.source_id where v.current_name_en = 'Battir'
                    """, Long.class));
        });
    }


    @Test
    void searchesArabicEnglishAndAlternativeNamesWithoutDuplicateVillages() throws Exception {
        long id = createVillage("قرية الاختبار للبحث");
        jdbc.update("update village set current_name_en = ? where id = ?", "SearchFixtureEnglish", id);
        jdbc.update("""
                insert into village_name (village_id, name, name_type, language)
                values (?, 'SearchFixtureAlias', 'ALTERNATIVE', 'en'),
                       (?, 'SearchFixtureAlias older', 'FORMER', 'en')
                """, id, id);

        for (String term : List.of("الاختبار للبحث", "searchfixtureenglish", "searchfixturealias")) {
            var response = request("GET", "/api/v1/villages?q=" +
                    java.net.URLEncoder.encode(term, java.nio.charset.StandardCharsets.UTF_8), null, null);
            assertEquals(200, response.statusCode(), response.body());
            var page = json.readTree(response.body());
            assertEquals(1, page.path("totalElements").asInt());
            assertEquals(id, page.path("content").get(0).path("id").asLong());
        }
    }

    @Test
    void filtersSortsAndPaginatesVillages() throws Exception {
        long first = createVillage("Pagination fixture A");
        long second = createVillage("Pagination fixture B");
        jdbc.update("update village set governorate = ? where id in (?, ?)", "PaginationFixture", first, second);
        String path = "/api/v1/villages?governorate=PaginationFixture&size=1";

        assertVillagePage(path + "&sort=id,asc&page=0", first);
        assertVillagePage(path + "&sort=id,asc&page=1", second);
        assertVillagePage(path + "&sort=id,desc&page=0", second);

        var empty = request("GET", path + "&q=termThatDoesNotExist", null, null);
        assertEquals(200, empty.statusCode(), empty.body());
        assertEquals(0, json.readTree(empty.body()).path("totalElements").asInt());
    }

    private void assertVillagePage(String path, long expectedId) throws Exception {
        var response = request("GET", path, null, null);
        assertEquals(200, response.statusCode(), response.body());
        var page = json.readTree(response.body());
        assertEquals(2, page.path("totalElements").asInt());
        assertEquals(1, page.path("content").size());
        assertEquals(expectedId, page.path("content").get(0).path("id").asLong());
    }

    @Test
    void returnsNearbyVillagesInDistanceOrderAndHonorsRadiusAndLimit() throws Exception {
        long origin = createVillage("Nearby origin");
        long first = createVillage("Nearby first");
        long second = createVillage("Nearby second");
        long far = createVillage("Nearby outside radius");
        jdbc.update("update village set latitude = 0, longitude = 0 where id = ?", origin);
        jdbc.update("update village set latitude = 0, longitude = 0.01 where id = ?", first);
        jdbc.update("update village set latitude = 0, longitude = 0.02 where id = ?", second);
        jdbc.update("update village set latitude = 0, longitude = 2 where id = ?", far);
        String path = "/api/v1/villages/" + origin + "/location/nearby";

        var response = request("GET", path + "?radiusKm=5", null, null);
        assertEquals(200, response.statusCode(), response.body());
        var results = json.readTree(response.body());
        assertEquals(2, results.size());
        assertEquals(first, results.get(0).path("id").asLong());
        assertEquals(second, results.get(1).path("id").asLong());
        assertEquals(1.112, results.get(0).path("distanceKm").asDouble(), 0.01);
        assertEquals(1, json.readTree(request("GET", path + "?limit=1", null, null).body()).size());
        assertEquals(400, request("GET", path + "?radiusKm=0", null, null).statusCode());
        assertEquals(404, request("GET", "/api/v1/villages/9223372036854775807/location/nearby",
                null, null).statusCode());
    }

    private void authenticateEditors() {
        when(decoder.decode("editor")).thenReturn(token("editor", "EDITOR"));
        when(decoder.decode("reviewer")).thenReturn(token("reviewer", "REVIEWER"));
        when(decoder.decode("viewer")).thenReturn(token("viewer", "VIEWER"));
    }

    private long createVillage(String name) {
        return jdbc.queryForObject(
                "insert into village (current_name_ar) values (?) returning id", Long.class, name);
    }

    private long createSource(String title) {
        return jdbc.queryForObject("insert into source (title) values (?) returning id", Long.class, title);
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
