package ps.qaryati.geography.service;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import ps.qaryati.geography.domain.VillageLocation;
import ps.qaryati.geography.port.GeocodingPort;
import ps.qaryati.geography.repository.VillageLocationRepository;
import ps.qaryati.shared.config.AuditContext;
import ps.qaryati.shared.exception.ResourceNotFoundException;
import ps.qaryati.village.repository.VillageRepository;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@RequiredArgsConstructor
public class VillageLocationService {
    private final VillageLocationRepository locations;
    private final VillageRepository villages;
    private final GeocodingPort geocoder;
    private final TransactionTemplate transactions;
    private final AuditContext audit;
    private final JdbcClient jdbc;

    public record NearbyVillage(long id, String nameAr, String nameEn, double distanceKm) {}

    public List<NearbyVillage> findNearby(Long villageId, double radiusKm, int limit) {
        if (!Double.isFinite(radiusKm) || radiusKm <= 0 || radiusKm > 100 || limit < 1 || limit > 100) {
            throw new ResponseStatusException(BAD_REQUEST, "radiusKm must be greater than 0 and at most 100; limit must be 1 to 100");
        }
        if (!villages.existsById(villageId)) {
            throw new ResourceNotFoundException("Village", villageId);
        }
        return jdbc.sql("""
                with coordinates as (
                    select v.id, v.current_name_ar, v.current_name_en,
                           coalesce(l.latitude, v.latitude) as lat,
                           coalesce(l.longitude, v.longitude) as lon
                    from village v left join village_locations l on l.village_id = v.id
                ), distances as (
                    select candidate.id, candidate.current_name_ar, candidate.current_name_en,
                           6371.0088 * acos(least(1.0, greatest(-1.0,
                               sin(radians(origin.lat)) * sin(radians(candidate.lat)) +
                               cos(radians(origin.lat)) * cos(radians(candidate.lat)) *
                               cos(radians(candidate.lon - origin.lon))
                           ))) as distance_km
                    from coordinates origin cross join coordinates candidate
                    where origin.id = :id and candidate.id <> :id
                      and origin.lat is not null and origin.lon is not null
                      and candidate.lat is not null and candidate.lon is not null
                )
                select id, current_name_ar, current_name_en, distance_km from distances
                where distance_km <= :radius
                order by distance_km, id
                limit :limit
                """).param("id", villageId).param("radius", radiusKm).param("limit", limit)
                .query((row, index) -> new NearbyVillage(row.getLong("id"),
                        row.getString("current_name_ar"), row.getString("current_name_en"),
                        row.getDouble("distance_km")))
                .list();
    }

    public Optional<VillageLocation> getByVillageId(Long villageId) {
        return locations.findByVillageId(villageId);
    }

    public Optional<VillageLocation> syncFromGeocoding(Long villageId, String query) {
        if (query.isBlank() || query.length() > 200) {
            throw new ResponseStatusException(BAD_REQUEST, "Query must contain 1 to 200 characters");
        }
        if (!villages.existsById(villageId)) {
            throw new ResourceNotFoundException("Village", villageId);
        }
        return geocoder.geocode(query.strip()).map(result -> transactions.execute(status -> {
            villages.findForPopulationWrite(villageId)
                    .orElseThrow(() -> new ResourceNotFoundException("Village", villageId));
            audit.bindActor();
            var location = locations.findByVillageId(villageId)
                    .orElseGet(() -> new VillageLocation(villageId));
            location.apply(result);
            return locations.saveAndFlush(location);
        }));
    }
}
