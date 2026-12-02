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

    @GetMapping
    public ResponseEntity<VillageLocation> getLocation(@PathVariable Long villageId) {
        return ResponseEntity.of(service.getByVillageId(villageId));
    }
}
