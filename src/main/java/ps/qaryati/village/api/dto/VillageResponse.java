package ps.qaryati.village.api.dto;

import ps.qaryati.village.domain.VillageStatus;
import java.time.Instant;

public record VillageResponse(
        Long id,
        String nameAr,
        String nameEn,
        String nameOrigin,
        String governorate,
        String municipality,
        Double latitude,
        Double longitude,
        Double elevation,
        Double area,
        VillageStatus status,
        Long version,
        Instant createdAt,
        Instant updatedAt
) {
}