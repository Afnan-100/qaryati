package ps.qaryati.geography.controller;

import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ps.qaryati.geography.domain.VillageLocation;
import ps.qaryati.geography.service.VillageLocationService;

@RestController
@RequestMapping("/api/v1/villages/{villageId}/location")
public class VillageLocationController {

    private final VillageLocationService villageLocationService;

    public VillageLocationController(VillageLocationService villageLocationService) {
        this.villageLocationService = villageLocationService;
    }

    @PostMapping("/geocode")
    public ResponseEntity<VillageLocation> geocodeAndSave(
            @PathVariable UUID villageId,
            @RequestParam String query) {
        return ResponseEntity.ok(villageLocationService.geocodeAndSave(villageId, query));
    }

    @GetMapping
    public ResponseEntity<VillageLocation> getLocation(@PathVariable UUID villageId) {
        return villageLocationService.getByVillageId(villageId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}