package ps.qaryati.history.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ps.qaryati.history.domain.VillageHistoricalEvent;

import java.util.List;

public interface VillageHistoricalEventRepository
        extends JpaRepository<VillageHistoricalEvent, Long> {

    List<VillageHistoricalEvent> findByVillageIdOrderByEventYearAscIdAsc(Long villageId);
}