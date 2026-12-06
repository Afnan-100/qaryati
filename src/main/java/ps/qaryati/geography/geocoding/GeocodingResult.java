package ps.qaryati.geography.geocoding;

import java.math.BigDecimal;

public record GeocodingResult(
        BigDecimal latitude,
        BigDecimal longitude,
        String governorate,
        String displayName,
        String provider
) {
}