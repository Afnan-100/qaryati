package ps.qaryati.population.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreatePopulationRecordRequest(
        
        @NotNull(message = "Population is required")
        @Min(value = 0, message = "Population must be positive")
        Long population,

        @NotNull(message = "Reference year is required")
        @Min(value = 1, message = "Reference year must be valid")
        Integer referenceYear,

        Long sourceId, // اختياري

        @Size(max = 1000, message = "Notes too long")
        String notes
) {
}