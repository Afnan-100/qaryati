package ps.qaryati.geography.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ps.qaryati.geography.domain.VillageLocation;
import ps.qaryati.geography.geocoding.GeocodingResult;
import ps.qaryati.geography.port.GeocodingPort;
import ps.qaryati.geography.repository.VillageLocationRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class VillageLocationService {

    private final VillageLocationRepository locationRepository;
    private final GeocodingPort geocodingPort;

    public VillageLocationService(
            VillageLocationRepository locationRepository,
            GeocodingPort geocodingPort
    ) {
        this.locationRepository = locationRepository;
        this.geocodingPort = geocodingPort;
    }

    public Optional<VillageLocation> getByVillageId(Long villageId) {
        return locationRepository.findByVillageId(villageId);
    }

    public List<VillageLocation> getByGovernorate(String governorate) {
        return locationRepository.findByGovernorateIgnoreCase(governorate);
    }

    public Optional<GeocodingResult> searchLocation(String query) {
        return geocodingPort.geocode(query);
    }

    @Transactional
    public VillageLocation saveOrUpdate(
            Long villageId,
            BigDecimal latitude,
            BigDecimal longitude,
            String governorate,
            String locationDescription,
            String nearbyPlaces,
            Integer elevationM,
            BigDecimal areaKm2,
            String sourceProvider
    ) {
        return locationRepository.findByVillageId(villageId)
                .map(existing -> {
                    existing.updateDetails(
                            latitude,
                            longitude,
                            governorate,
                            locationDescription,
                            nearbyPlaces,
                            elevationM,
                            areaKm2,
                            sourceProvider
                    );
                    return existing;
                })
                .orElseGet(() -> locationRepository.save(new VillageLocation(
                        villageId,
                        latitude,
                        longitude,
                        governorate,
                        locationDescription,
                        nearbyPlaces,
                        elevationM,
                        areaKm2,
                        sourceProvider
                )));
    }

    @Transactional
    public Optional<VillageLocation> syncFromGeocoding(Long villageId, String query) {
        return geocodingPort.geocode(query)
                .map(result -> saveOrUpdate(
                        villageId,
                        result.latitude(),
                        result.longitude(),
                        result.governorate(),
                        result.displayName(),
                        null,
                        null,
                        null,
                        result.provider()
                ));
    }
}