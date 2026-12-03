package ps.qaryati.population.api.dto;

import java.time.Instant;

public record PopulationRecordResponse(
        Long id,
        Long population,
        Integer referenceYear,
        Long sourceId,
        String sourceTitle,
        String notes,
        Boolean verified,
        Instant createdAt,
        String sourceUrl,
        boolean missingSource,
        boolean conflictingValues
) {
}