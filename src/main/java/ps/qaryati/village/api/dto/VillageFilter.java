package ps.qaryati.village.api.dto;

import ps.qaryati.village.domain.VillageStatus;

/**
 * Filter criteria for village search.
 */
public record VillageFilter(
        String q,
        String governorate,
        VillageStatus status
) {
}