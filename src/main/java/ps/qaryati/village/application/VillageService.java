package ps.qaryati.village.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ps.qaryati.shared.exception.ResourceNotFoundException;
import ps.qaryati.village.api.VillageMapper;
import ps.qaryati.village.api.dto.CreateVillageRequest;
import ps.qaryati.village.api.dto.UpdateVillageRequest;
import ps.qaryati.village.api.dto.VillageFilter;
import ps.qaryati.village.api.dto.VillageResponse;
import ps.qaryati.village.domain.Village;
import ps.qaryati.village.repository.VillageRepository;
import ps.qaryati.village.repository.VillageSpecifications;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class VillageService {

    private final VillageRepository villageRepository;
    private final VillageMapper villageMapper;

    public Page<VillageResponse> list(VillageFilter filter, Pageable pageable) {
        Specification<Village> spec = VillageSpecifications.fromFilter(filter);
        return villageRepository.findAll(spec, pageable).map(villageMapper::toResponse);
    }

    public VillageResponse getById(Long id) {
        return villageMapper.toResponse(findByIdOrThrow(id));
    }

    @Transactional
    public VillageResponse create(CreateVillageRequest request) {
        log.info("Creating village: {}", request.currentNameAr());
        Village village = villageMapper.toEntity(request);
        Village saved = villageRepository.save(village);
        log.info("Village created with id={}", saved.getId());
        return villageMapper.toResponse(saved);
    }

    @Transactional
    public VillageResponse update(Long id, UpdateVillageRequest request) {
        log.info("Updating village id={}", id);
        Village village = findByIdOrThrow(id);
        villageMapper.updateEntity(request, village);
        Village saved = villageRepository.save(village);
        return villageMapper.toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        log.info("Deleting village id={}", id);
        Village village = findByIdOrThrow(id);
        villageRepository.delete(village);
    }

    private Village findByIdOrThrow(Long id) {
        return villageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Village", id));
    }
}