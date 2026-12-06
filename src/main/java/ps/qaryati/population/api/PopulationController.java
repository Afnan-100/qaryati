package ps.qaryati.population.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ps.qaryati.population.api.dto.CreatePopulationRecordRequest;
import ps.qaryati.population.api.dto.PopulationRecordResponse;
import ps.qaryati.population.application.PopulationService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/villages/{villageId}/population")
@RequiredArgsConstructor
public class PopulationController {

    private final PopulationService populationService;

    @GetMapping
    public List<PopulationRecordResponse> getHistory(@PathVariable Long villageId) {
        return populationService.getHistory(villageId);
    }

    @PutMapping("/{recordId}/verification")
    public PopulationRecordResponse verify(@PathVariable Long villageId, @PathVariable Long recordId) {
        return populationService.verify(villageId, recordId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PopulationRecordResponse addRecord(
            @PathVariable Long villageId,
            @Valid @RequestBody CreatePopulationRecordRequest request
    ) {
        return populationService.addRecord(villageId, request);
    }
}