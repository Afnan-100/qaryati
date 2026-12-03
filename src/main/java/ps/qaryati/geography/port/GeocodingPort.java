package ps.qaryati.geography.port;

import ps.qaryati.geography.geocoding.GeocodingResult;

import java.util.Optional;

public interface GeocodingPort {

    Optional<GeocodingResult> geocode(String query);
}