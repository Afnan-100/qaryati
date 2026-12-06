package ps.qaryati.history.application;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ps.qaryati.history.api.dto.CreateVillageFeatureRequest;
import ps.qaryati.history.api.dto.VillageFeatureResponse;
import ps.qaryati.history.domain.VillageLandmark;
import ps.qaryati.history.repository.VillageLandmarkRepository;
import ps.qaryati.population.repository.SourceRepository;
import ps.qaryati.shared.exception.ResourceNotFoundException;
import ps.qaryati.village.repository.VillageRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VillageLandmarkService {
    private final VillageLandmarkRepository repository;
    private final VillageRepository villageRepository;
    private final SourceRepository sourceRepository;
    private final VillageHistoryAudit audit;

    public List<VillageFeatureResponse> list(Long villageId) {
        requireVillage(villageId);
        return repository.findByVillageIdOrderByIdAsc(villageId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public VillageFeatureResponse create(Long villageId, CreateVillageFeatureRequest request) {
        requireVillage(villageId);
        Long sourceId = request.sourceId();
        if (sourceId != null && !sourceRepository.existsById(sourceId)) {
            throw new ResourceNotFoundException("Source", sourceId);
        }

        VillageLandmark entry = new VillageLandmark();
        entry.setVillageId(villageId);
        entry.setName(request.name().strip());
        entry.setType(request.type().strip());
        entry.setDescription(request.description());
        entry.setSourceId(sourceId);
        var saved = repository.save(entry);
        audit.record(villageId, VillageHistoryAudit.Action.LANDMARK_CREATED, saved.getId());
        return toResponse(saved);
    }

    private void requireVillage(Long villageId) {
        if (!villageRepository.existsById(villageId)) {
            throw new ResourceNotFoundException("Village", villageId);
        }
    }

    private VillageFeatureResponse toResponse(VillageLandmark entry) {
        return new VillageFeatureResponse(
                entry.getId(), entry.getVillageId(), entry.getName(),
                entry.getType(), entry.getDescription(), entry.getSourceId()
        );
    }
}
