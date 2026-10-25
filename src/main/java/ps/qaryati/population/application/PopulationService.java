package ps.qaryati.population.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ps.qaryati.population.api.dto.CreatePopulationRecordRequest;
import ps.qaryati.population.api.dto.PopulationRecordResponse;
import ps.qaryati.population.domain.PopulationRecord;
import ps.qaryati.population.domain.Source;
import ps.qaryati.population.repository.PopulationRecordRepository;
import ps.qaryati.population.repository.SourceRepository;
import ps.qaryati.shared.exception.ResourceNotFoundException;
import ps.qaryati.village.domain.Village;
import ps.qaryati.village.repository.VillageRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PopulationService {

    private final PopulationRecordRepository populationRepository;
    private final VillageRepository villageRepository;
    private final SourceRepository sourceRepository;

    public List<PopulationRecordResponse> getHistory(Long villageId) {
        if (!villageRepository.existsById(villageId)) {
            throw new ResourceNotFoundException("Village", villageId);
        }
        return populationRepository.findByVillageIdOrderByReferenceYearDesc(villageId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public PopulationRecordResponse addRecord(Long villageId, CreatePopulationRecordRequest request) {
        Village village = villageRepository.findById(villageId)
                .orElseThrow(() -> new ResourceNotFoundException("Village", villageId));

        Source source = null;
        if (request.sourceId() != null) {
            source = sourceRepository.findById(request.sourceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Source", request.sourceId()));
        }

        PopulationRecord record = PopulationRecord.builder()
                .village(village)
                .population(request.population())
                .referenceYear(request.referenceYear())
                .source(source)
                .notes(request.notes())
                .build();

        PopulationRecord saved = populationRepository.save(record);
        log.info("Population record added for village {}: year {} = {}", villageId, request.referenceYear(), request.population());
        
        return toResponse(saved);
    }

    private PopulationRecordResponse toResponse(PopulationRecord record) {
        return new PopulationRecordResponse(
                record.getId(),
                record.getPopulation(),
                record.getReferenceYear(),
                record.getSource() != null ? record.getSource().getId() : null,
                record.getSource() != null ? record.getSource().getTitle() : null,
                record.getNotes(),
                record.getVerified(),
                record.getCreatedAt()
        );
    }
}