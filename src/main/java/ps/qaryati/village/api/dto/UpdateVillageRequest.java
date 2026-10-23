package ps.qaryati.village.api.dto;

import jakarta.validation.constraints.*;
import ps.qaryati.village.domain.VillageStatus;

import java.math.BigDecimal;

/**
 * Request body for updating an existing Village.
 * All fields are optional (PATCH semantics).
 */
public record UpdateVillageRequest(

        @Size(max = 255, message = "Arabic name must not exceed 255 characters")
        String currentNameAr,

        @Size(max = 255, message = "English name must not exceed 255 characters")
        String currentNameEn,

        String nameOrigin,

        @Size(max = 100, message = "Governorate must not exceed 100 characters")
        String governorate,

        @DecimalMin(value = "-90.0", message = "Latitude must be >= -90")
        @DecimalMax(value = "90.0", message = "Latitude must be <= 90")
        BigDecimal latitude,

        @DecimalMin(value = "-180.0", message = "Longitude must be >= -180")
        @DecimalMax(value = "180.0", message = "Longitude must be <= 180")
        BigDecimal longitude,

        @Min(value = -500, message = "Elevation too low")
        @Max(value = 5000, message = "Elevation too high")
        Integer elevationM,

        @DecimalMin(value = "0.0", message = "Area must be positive")
        BigDecimal areaKm2,

        VillageStatus status
) {
}