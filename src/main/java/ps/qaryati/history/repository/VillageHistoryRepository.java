package ps.qaryati.history.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ps.qaryati.history.domain.VillageHistory;

public interface VillageHistoryRepository
        extends JpaRepository<VillageHistory, Long> {
}