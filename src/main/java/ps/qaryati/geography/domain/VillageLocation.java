package ps.qaryati.geography.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import ps.qaryati.geography.geocoding.GeocodingResult;

@Entity
@Table(name = "village_locations")
@Getter
public class VillageLocation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "village_id")
    private Long villageId;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String governorate;
    @Column(name = "location_description")
    private String locationDescription;
    @Column(name = "nearby_places")
    private String nearbyPlaces;
    @Column(name = "elevation_m")
    private Integer elevationM;
    @Column(name = "area_km2")
    private BigDecimal areaKm2;
    @Column(name = "source_provider")
    private String sourceProvider;
    @Column(name = "created_at")
    private Instant createdAt;
    @Column(name = "updated_at")
    private Instant updatedAt;

    protected VillageLocation() {}

    public VillageLocation(Long villageId) {
        this.villageId = villageId;
    }

    public void apply(GeocodingResult result) {
        latitude = result.latitude();
        longitude = result.longitude();
        if (result.governorate() != null) {
            governorate = result.governorate();
        }
        locationDescription = result.displayName();
        sourceProvider = result.provider();
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }
}
