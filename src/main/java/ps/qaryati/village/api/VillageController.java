package ps.qaryati.village.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ps.qaryati.village.api.dto.*;
import ps.qaryati.village.application.VillageService;
import ps.qaryati.village.domain.VillageStatus;
import ps.qaryati.village.api.dto.CreateVillageNameRequest;
import ps.qaryati.village.api.dto.VillageNameResponse;
import java.util.List;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/villages")
@RequiredArgsConstructor
public class VillageController {

    private final VillageService villageService;

    @GetMapping
    public Page<VillageResponse> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String governorate,
            @RequestParam(required = false) VillageStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id,asc") String sort
    ) {
        VillageFilter filter = new VillageFilter(q, governorate, status);
        Pageable pageable = buildPageable(page, size, sort);
        return villageService.list(filter, pageable);
    }

    @GetMapping("/{id}")
    public VillageResponse getById(@PathVariable Long id) {
        return villageService.getById(id);
    }

    @PostMapping
    public ResponseEntity<VillageResponse> create(@Valid @RequestBody CreateVillageRequest request) {
        VillageResponse created = villageService.create(request);
        return ResponseEntity
                .created(URI.create("/api/v1/villages/" + created.id()))
                .body(created);
    }

    @PutMapping("/{id}")
    public VillageResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateVillageRequest request
    ) {
        return villageService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        villageService.delete(id);
    }
        // ===== Village Names =====

    @GetMapping("/{id}/names")
    public List<VillageNameResponse> listNames(@PathVariable Long id) {
        return villageService.listNames(id);
    }

    @PostMapping("/{id}/names")
    public ResponseEntity<VillageNameResponse> addName(
            @PathVariable Long id,
            @Valid @RequestBody CreateVillageNameRequest request
    ) {
        VillageNameResponse created = villageService.addName(id, request);
        return ResponseEntity
                .created(URI.create("/api/v1/villages/" + id + "/names/" + created.id()))
                .body(created);
    }

    @DeleteMapping("/{id}/names/{nameId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeName(
            @PathVariable Long id,
            @PathVariable Long nameId
    ) {
        villageService.removeName(id, nameId);
    }

    private Pageable buildPageable(int page, int size, String sort) {
        String[] parts = sort.split(",");
        String field = parts[0];
        Sort.Direction direction = parts.length > 1 && parts[1].equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        return PageRequest.of(page, Math.min(size, 100), Sort.by(direction, field));
    }
}