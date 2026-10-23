package ps.qaryati.village.api.dto;

import ps.qaryati.village.domain.VillageStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record VillageResponse(
        Long id,
        String currentNameAr,
        String currentNameEn,
        String nameOrigin,
        String governorate,
        BigDecimal latitude,
        BigDecimal longitude,
        Integer elevationM,
        BigDecimal areaKm2,
        VillageStatus status,
        Long version,
        Instant createdAt,
        Instant updatedAt
) {
}