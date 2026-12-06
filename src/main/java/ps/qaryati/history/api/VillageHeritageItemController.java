package ps.qaryati.history.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ps.qaryati.history.api.dto.CreateVillageFeatureRequest;
import ps.qaryati.history.api.dto.VillageFeatureResponse;
import ps.qaryati.history.application.VillageHeritageItemService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/villages/{villageId}/heritage")
@RequiredArgsConstructor
public class VillageHeritageItemController {
    private final VillageHeritageItemService service;

    @GetMapping
    public List<VillageFeatureResponse> list(@PathVariable Long villageId) {
        return service.list(villageId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VillageFeatureResponse create(
            @PathVariable Long villageId,
            @Valid @RequestBody CreateVillageFeatureRequest request
    ) {
        return service.create(villageId, request);
    }
}
