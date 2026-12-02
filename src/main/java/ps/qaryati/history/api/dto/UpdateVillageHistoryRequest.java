package ps.qaryati.history.api.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateVillageHistoryRequest(
        @NotBlank String overview,
        Long sourceId
) {
}