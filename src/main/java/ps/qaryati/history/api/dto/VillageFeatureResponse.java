package ps.qaryati.history.api.dto;

public record VillageFeatureResponse(
        Long id,
        Long villageId,
        String name,
        String type,
        String description,
        Long sourceId
) {
}
