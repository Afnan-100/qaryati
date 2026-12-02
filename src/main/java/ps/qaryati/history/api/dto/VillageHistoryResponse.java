package ps.qaryati.history.api.dto;

import java.util.List;

public record VillageHistoryResponse(
        Long villageId,
        String overview,
        Long overviewSourceId,
        List<HistoricalEvent> events
) {
    public record HistoricalEvent(
            Long id,
            String title,
            String description,
            Integer eventYear,
            String period,
            Long sourceId
    ) {
    }
}