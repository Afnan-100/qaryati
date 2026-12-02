package ps.qaryati.history.application;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ps.qaryati.history.api.dto.VillageHistoryResponse;
import ps.qaryati.history.domain.VillageHistory;
import ps.qaryati.history.repository.VillageHistoricalEventRepository;
import ps.qaryati.history.repository.VillageHistoryRepository;
import ps.qaryati.shared.exception.ResourceNotFoundException;
import ps.qaryati.village.repository.VillageRepository;
import ps.qaryati.history.api.dto.UpdateVillageHistoryRequest;
import ps.qaryati.population.repository.SourceRepository;
import ps.qaryati.history.api.dto.CreateHistoricalEventRequest;
import ps.qaryati.history.domain.VillageHistoricalEvent;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VillageHistoryService {

    private final SourceRepository sourceRepository;
    private final VillageHistoryAudit audit;
    private final VillageRepository villageRepository;
    private final VillageHistoryRepository historyRepository;
    private final VillageHistoricalEventRepository eventRepository;

    public VillageHistoryResponse getHistory(Long villageId) {
        if (!villageRepository.existsById(villageId)) {
            throw new ResourceNotFoundException("Village", villageId);
        }

        var history = historyRepository.findById(villageId);
        var events = eventRepository.findByVillageIdOrderByEventYearAscIdAsc(villageId)
                .stream()
                .map(this::toEventResponse)
                .toList();

        return new VillageHistoryResponse(
                villageId,
                history.map(VillageHistory::getOverview).orElse(null),
                history.map(VillageHistory::getSourceId).orElse(null),
                events
        );
    }
    @Transactional
    public VillageHistoryResponse updateOverview(
            Long villageId, UpdateVillageHistoryRequest request
    ) {
        if (!villageRepository.existsById(villageId)) {
            throw new ResourceNotFoundException("Village", villageId);
        }

        Long sourceId = request.sourceId();
        if (sourceId != null && !sourceRepository.existsById(sourceId)) {
            throw new ResourceNotFoundException("Source", sourceId);
        }

        var existing = historyRepository.findById(villageId);
        VillageHistory history = existing.orElseGet(VillageHistory::new);
        history.setVillageId(villageId);
        history.setOverview(request.overview().strip());
        history.setSourceId(sourceId);
        historyRepository.save(history);
        var action = existing.isPresent() ? VillageHistoryAudit.Action.OVERVIEW_UPDATED
                : VillageHistoryAudit.Action.OVERVIEW_CREATED;
        audit.record(villageId, action, villageId);

        return getHistory(villageId);
    }
    @Transactional
    public VillageHistoryResponse.HistoricalEvent addEvent(
            Long villageId, CreateHistoricalEventRequest request
    ) {
        if (!villageRepository.existsById(villageId)) {
            throw new ResourceNotFoundException("Village", villageId);
        }

        Long sourceId = request.sourceId();
        if (sourceId != null && !sourceRepository.existsById(sourceId)) {
            throw new ResourceNotFoundException("Source", sourceId);
        }

        VillageHistoricalEvent event = new VillageHistoricalEvent();
        event.setVillageId(villageId);
        event.setTitle(request.title().strip());
        event.setDescription(request.description());
        event.setEventYear(request.eventYear());
        event.setPeriod(request.period());
        event.setSourceId(sourceId);

        var saved = eventRepository.save(event);
        audit.record(villageId, VillageHistoryAudit.Action.EVENT_CREATED, saved.getId());
        return toEventResponse(saved);
    }

    private VillageHistoryResponse.HistoricalEvent toEventResponse(
            VillageHistoricalEvent event
    ) {
        return new VillageHistoryResponse.HistoricalEvent(
                event.getId(),
                event.getTitle(),
                event.getDescription(),
                event.getEventYear(),
                event.getPeriod(),
                event.getSourceId()
        );
    }
}