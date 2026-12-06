package ps.qaryati.village.api.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateVillageRequest(

        @NotBlank(message = "Village name is required")
        @Size(max = 150, message = "Village name must not exceed 150 characters")
        String nameAr,

        @Size(max = 150, message = "English name must not exceed 150 characters")
        String nameEn,

        @Size(max = 500, message = "Name origin must not exceed 500 characters")
        String nameOrigin,

        @Size(max = 100, message = "Governorate must not exceed 100 characters")
        String governorate,

        @Size(max = 150, message = "Municipality must not exceed 150 characters")
        String municipality,

        @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
        @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
        Double latitude,

        @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
        @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
        Double longitude,

        Double elevation,

        Double area,
        Long sourceId
) {
}