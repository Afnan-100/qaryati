package ps.qaryati.village.api.dto;

import ps.qaryati.village.domain.NameType;

import java.time.Instant;

public record VillageNameResponse(
        Long id,
        String name,
        NameType nameType,
        String language,
        String notes,
        Instant createdAt
) {
}