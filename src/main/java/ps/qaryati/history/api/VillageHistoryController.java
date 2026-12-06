package ps.qaryati.history.api;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ps.qaryati.history.api.dto.VillageHistoryResponse;
import ps.qaryati.history.application.VillageHistoryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ps.qaryati.history.api.dto.UpdateVillageHistoryRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import ps.qaryati.history.api.dto.CreateHistoricalEventRequest;

@RestController
@RequestMapping("/api/v1/villages/{villageId}/history")
@RequiredArgsConstructor
public class VillageHistoryController {

    private final VillageHistoryService historyService;

    @GetMapping
    public VillageHistoryResponse getHistory(@PathVariable Long villageId) {
        return historyService.getHistory(villageId);
    }
    @PutMapping
    public VillageHistoryResponse updateOverview(
            @PathVariable Long villageId,
            @Valid @RequestBody UpdateVillageHistoryRequest request
    ) {
        return historyService.updateOverview(villageId, request);
    }
    @PostMapping("/events")
    @ResponseStatus(HttpStatus.CREATED)
    public VillageHistoryResponse.HistoricalEvent addEvent(
            @PathVariable Long villageId,
            @Valid @RequestBody CreateHistoricalEventRequest request
    ) {
        return historyService.addEvent(villageId, request);
    }
}