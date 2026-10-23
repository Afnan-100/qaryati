package ps.qaryati.village.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ps.qaryati.village.domain.Village;
import ps.qaryati.village.domain.VillageStatus;

import java.util.List;
import java.util.Optional;

@Repository
public interface VillageRepository extends JpaRepository<Village, Long> {

    Optional<Village> findByCurrentNameAr(String currentNameAr);

    List<Village> findByGovernorate(String governorate);

    List<Village> findByStatus(VillageStatus status);

    boolean existsByCurrentNameAr(String currentNameAr);
}