package ps.qaryati.history.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateHistoricalEventRequest(
        @NotBlank @Size(max = 255) String title,
        String description,
        Integer eventYear,
        @Size(max = 100) String period,
        Long sourceId
) {
}