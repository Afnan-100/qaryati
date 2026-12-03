package ps.qaryati.village.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ps.qaryati.village.domain.Village;

@Repository
public interface VillageRepository extends
        JpaRepository<Village, Long>,
        JpaSpecificationExecutor<Village> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select village from Village village where village.id = :id")
    Optional<Village> findForPopulationWrite(@Param("id") Long id);
}