package ps.qaryati.geography.service;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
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
