package ps.qaryati.geography.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ps.qaryati.geography.domain.VillageLocation;
import ps.qaryati.geography.service.VillageLocationService;

@RestController
@RequestMapping("/api/v1/villages/{villageId}/location")
public class VillageLocationController {
    private final VillageLocationService service;

    public VillageLocationController(VillageLocationService service) {
        this.service = service;
    }

    @PostMapping("/geocode")
    public ResponseEntity<VillageLocation> geocodeAndSave(@PathVariable Long villageId,
                                                         @RequestParam String query) {
        return ResponseEntity.of(service.syncFromGeocoding(villageId, query));
    }

    @GetMapping("/nearby")
    public java.util.List<VillageLocationService.NearbyVillage> getNearby(
            @PathVariable Long villageId,
            @RequestParam(defaultValue = "10") double radiusKm,
            @RequestParam(defaultValue = "20") int limit) {
        return service.findNearby(villageId, radiusKm, limit);
    }

    @GetMapping
    public ResponseEntity<VillageLocation> getLocation(@PathVariable Long villageId) {
        return ResponseEntity.of(service.getByVillageId(villageId));
    }
}
