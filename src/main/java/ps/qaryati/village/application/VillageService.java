package ps.qaryati.village.application;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import ps.qaryati.shared.exception.ResourceNotFoundException;
import ps.qaryati.village.api.VillageMapper;
import ps.qaryati.village.api.dto.*;
import ps.qaryati.village.domain.Village;
import ps.qaryati.village.domain.VillageName;
import ps.qaryati.village.repository.VillageRepository;
import ps.qaryati.village.repository.VillageSpecifications;

import ps.qaryati.shared.config.AuditContext;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class VillageService {

    private final VillageRepository villageRepository;
    private final VillageMapper villageMapper;
    private final AuditContext audit;
    private final EntityManager entityManager;

    public Page<VillageResponse> list(VillageFilter filter, Pageable pageable) {
        return villageRepository.findAll(VillageSpecifications.withFilter(filter), pageable)
                .map(villageMapper::toResponse);
    }

    public VillageResponse getById(Long id) {
        return villageRepository.findById(id)
                .map(villageMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Village", id));
    }

    @Transactional
    public VillageResponse create(CreateVillageRequest request) {
        audit.bindActor();
        audit.bindCitation(request.sourceId());
        Village village = villageMapper.toEntity(request);
        Village saved = villageRepository.save(village);
        log.info("Village created with ID: {}", saved.getId());
        return villageMapper.toResponse(saved);
    }

    @Transactional
    public VillageResponse update(Long id, UpdateVillageRequest request) {
        audit.bindActor();
        audit.bindCitation(request.sourceId());
        Village village = villageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Village", id));
        
        if (request.status() != null && request.status() != village.getStatus()) {
            var authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || authentication.getAuthorities().stream()
                    .noneMatch(authority -> authority.getAuthority().equals("ROLE_REVIEWER"))) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Changing village status requires a reviewer");
            }
        }
        villageMapper.updateEntity(request, village);
        Village updated = villageRepository.save(village);
        log.info("Village updated with ID: {}", updated.getId());
        return villageMapper.toResponse(updated);
    }

    @Transactional
    public void delete(Long id) {
        audit.bindActor();
        if (!villageRepository.existsById(id)) {
            throw new ResourceNotFoundException("Village", id);
        }
        villageRepository.deleteById(id);
        log.info("Village deleted with ID: {}", id);
    }

    // --- إدارة الأسماء (Names) ---

    public List<VillageNameResponse> listNames(Long villageId) {
        Village village = villageRepository.findById(villageId)
                .orElseThrow(() -> new ResourceNotFoundException("Village", villageId));
        return village.getNames().stream()
                .map(villageMapper::toResponse)
                .toList();
    }

    @Transactional
    public VillageNameResponse addName(Long villageId, CreateVillageNameRequest request) {
        audit.bindActor();
        audit.bindCitation(request.sourceId());
        Village village = villageRepository.findById(villageId)
                .orElseThrow(() -> new ResourceNotFoundException("Village", villageId));

        VillageName name = villageMapper.toEntity(request);
        village.addName(name);
        entityManager.persist(name);
        log.info("Name added to village ID: {}", villageId);
        return villageMapper.toResponse(name);
    }

    @Transactional
    public void removeName(Long villageId, Long nameId) {
        audit.bindActor();
        Village village = villageRepository.findById(villageId)
                .orElseThrow(() -> new ResourceNotFoundException("Village", villageId));

        VillageName nameToRemove = village.getNames().stream()
                .filter(n -> n.getId().equals(nameId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("VillageName", nameId));

        village.removeName(nameToRemove);
        villageRepository.save(village);
        log.info("Name removed from village ID: {}", villageId);
    }
}