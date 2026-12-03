package ps.qaryati.village.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ps.qaryati.village.domain.NameType;

public record CreateVillageNameRequest(

        @NotBlank(message = "Name is required")
        @Size(max = 255, message = "Name must not exceed 255 characters")
        String name,

        @NotNull(message = "Name type is required")
        NameType nameType,

        @Size(max = 10, message = "Language must not exceed 10 characters")
        String language,

        String notes,
        Long sourceId
) {
}