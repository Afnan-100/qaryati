package ps.qaryati.population.application;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ps.qaryati.population.api.dto.CreatePopulationRecordRequest;
import ps.qaryati.population.api.dto.PopulationRecordResponse;
import ps.qaryati.population.domain.PopulationRecord;
import ps.qaryati.population.domain.Source;
import ps.qaryati.population.repository.PopulationRecordRepository;
import ps.qaryati.population.repository.SourceRepository;
import ps.qaryati.shared.config.AuditContext;
import ps.qaryati.shared.exception.ResourceNotFoundException;
import ps.qaryati.village.domain.Village;
import ps.qaryati.village.repository.VillageRepository;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PopulationService {

    private final PopulationRecordRepository populationRepository;
    private final VillageRepository villageRepository;
    private final SourceRepository sourceRepository;
    private final AuditContext audit;

    public List<PopulationRecordResponse> getHistory(Long villageId) {
        if (!villageRepository.existsById(villageId)) {
            throw new ResourceNotFoundException("Village", villageId);
        }
        var records = populationRepository.findByVillageIdOrderByReferenceYearDesc(villageId);
        var valuesByYear = records.stream().collect(Collectors.groupingBy(
                PopulationRecord::getReferenceYear,
                Collectors.mapping(PopulationRecord::getPopulation, Collectors.toSet())));
        return records.stream()
                .map(record -> toResponse(record, valuesByYear.get(record.getReferenceYear())))
                .toList();
    }

    @Transactional
    public PopulationRecordResponse addRecord(Long villageId, CreatePopulationRecordRequest request) {
        Village village = lockVillage(villageId);
        Source source = request.sourceId() == null ? null : sourceRepository.findById(request.sourceId())
                .orElseThrow(() -> new ResourceNotFoundException("Source", request.sourceId()));

        audit.bindActor();
        PopulationRecord record = populationRepository.save(PopulationRecord.builder()
                .village(village)
                .population(request.population())
                .referenceYear(request.referenceYear())
                .source(source)
                .notes(request.notes())
                .build());
        return toResponse(record, valuesForYear(villageId, record.getReferenceYear()));
    }

    @Transactional
    public PopulationRecordResponse verify(Long villageId, Long recordId) {
        lockVillage(villageId);
        var record = populationRepository.findByIdAndVillageId(recordId, villageId)
                .orElseThrow(() -> new ResourceNotFoundException("PopulationRecord", recordId));
        if (record.getSource() == null) {
            throw new ResponseStatusException(UNPROCESSABLE_ENTITY, "Verification requires a source");
        }

        var records = populationRepository.findByVillageIdAndReferenceYear(villageId, record.getReferenceYear());
        audit.bindActor();
        for (PopulationRecord candidate : records) {
            if (!candidate.getId().equals(recordId) && candidate.getVerified()) {
                candidate.setVerified(false);
            }
        }
        // Clear the prior selection before setting the next one for the unique index.
        populationRepository.flush();
        record.setVerified(true);
        return toResponse(record, records.stream()
                .map(PopulationRecord::getPopulation).collect(Collectors.toSet()));
    }

    private Village lockVillage(Long villageId) {
        return villageRepository.findForPopulationWrite(villageId)
                .orElseThrow(() -> new ResourceNotFoundException("Village", villageId));
    }

    private Set<Long> valuesForYear(Long villageId, Integer year) {
        return populationRepository.findByVillageIdAndReferenceYear(villageId, year).stream()
                .map(PopulationRecord::getPopulation).collect(Collectors.toSet());
    }

    private PopulationRecordResponse toResponse(PopulationRecord record, Set<Long> values) {
        Source source = record.getSource();
        return new PopulationRecordResponse(record.getId(), record.getPopulation(), record.getReferenceYear(),
                source == null ? null : source.getId(), source == null ? null : source.getTitle(),
                record.getNotes(), record.getVerified(), record.getCreatedAt(),
                source == null ? null : source.getUrl(), source == null, hasConflict(values));
    }

    static boolean hasConflict(Set<Long> distinctValues) {
        return distinctValues.size() > 1;
    }
}
