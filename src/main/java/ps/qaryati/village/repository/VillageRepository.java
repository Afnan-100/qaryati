package ps.qaryati.village.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import ps.qaryati.village.domain.Village;

@Repository
public interface VillageRepository extends
        JpaRepository<Village, Long>,
        JpaSpecificationExecutor<Village> {
}