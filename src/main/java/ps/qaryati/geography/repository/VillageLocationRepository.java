package ps.qaryati.geography.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ps.qaryati.geography.domain.VillageLocation;

import java.util.List;
import java.util.Optional;

public interface VillageLocationRepository extends JpaRepository<VillageLocation, Long> {

    Optional<VillageLocation> findByVillageId(Long villageId);

    boolean existsByVillageId(Long villageId);

    List<VillageLocation> findByGovernorateIgnoreCase(String governorate);
}