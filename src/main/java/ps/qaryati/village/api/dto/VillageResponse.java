package ps.qaryati.village.api.dto;

import ps.qaryati.village.domain.VillageStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Public representation of a Village for API responses.
 */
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
        Instant createdAt,
        Instant updatedAt
) {
}