
package ps.qaryati.village.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ps.qaryati.village.api.dto.*;
import ps.qaryati.village.application.VillageService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/villages")
@RequiredArgsConstructor
public class VillageController {

    private final VillageService villageService;

    @GetMapping
    public Page<VillageResponse> list(
            VillageFilter filter,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return villageService.list(filter, pageable);
    }

    @GetMapping("/{id}")
    public VillageResponse getById(@PathVariable Long id) {
        return villageService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VillageResponse create(@Valid @RequestBody CreateVillageRequest request) {
        return villageService.create(request);
    }

    @PutMapping("/{id}")
    public VillageResponse update(@PathVariable Long id, @Valid @RequestBody UpdateVillageRequest request) {
        return villageService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        villageService.delete(id);
    }

    // --- مسارات الأسماء ---

    @GetMapping("/{id}/names")
    public List<VillageNameResponse> listNames(@PathVariable Long id) {
        return villageService.listNames(id);
    }

    @PostMapping("/{id}/names")
    @ResponseStatus(HttpStatus.CREATED)
    public VillageNameResponse addName(
            @PathVariable Long id,
            @Valid @RequestBody CreateVillageNameRequest request
    ) {
        return villageService.addName(id, request);
    }

    @DeleteMapping("/{id}/names/{nameId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeName(@PathVariable Long id, @PathVariable Long nameId) {
        villageService.removeName(id, nameId);
    }
}