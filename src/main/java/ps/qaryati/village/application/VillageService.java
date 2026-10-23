package ps.qaryati.village.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ps.qaryati.shared.exception.ResourceNotFoundException;
import ps.qaryati.village.api.VillageMapper;
import ps.qaryati.village.api.dto.CreateVillageRequest;
import ps.qaryati.village.api.dto.VillageResponse;
import ps.qaryati.village.domain.Village;
import ps.qaryati.village.repository.VillageRepository;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class VillageService {

    private final VillageRepository villageRepository;
    private final VillageMapper villageMapper;

    public Page<VillageResponse> listAll(Pageable pageable) {
        log.debug("Fetching villages page {}", pageable);
        return villageRepository.findAll(pageable).map(villageMapper::toResponse);
    }

    public VillageResponse getById(Long id) {
        log.debug("Fetching village by id={}", id);
        Village village = villageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Village", id));
        return villageMapper.toResponse(village);
    }

    @Transactional
    public VillageResponse create(CreateVillageRequest request) {
        log.info("Creating village: {}", request.currentNameAr());
        Village village = villageMapper.toEntity(request);
        Village saved = villageRepository.save(village);
        log.info("Village created with id={}", saved.getId());
        return villageMapper.toResponse(saved);
    }
}