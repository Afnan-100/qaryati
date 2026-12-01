package ps.qaryati.history.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ps.qaryati.history.domain.VillageHeritageItem;

import java.util.List;

public interface VillageHeritageItemRepository extends JpaRepository<VillageHeritageItem, Long> {
    List<VillageHeritageItem> findByVillageIdOrderByIdAsc(Long villageId);
}
