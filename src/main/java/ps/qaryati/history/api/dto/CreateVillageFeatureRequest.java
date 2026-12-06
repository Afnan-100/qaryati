package ps.qaryati.history.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateVillageFeatureRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Size(max = 50) String type,
        String description,
        @Positive Long sourceId
) {
}
