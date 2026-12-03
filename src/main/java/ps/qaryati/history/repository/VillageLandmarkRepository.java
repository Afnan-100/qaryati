package ps.qaryati.history.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ps.qaryati.history.domain.VillageLandmark;

import java.util.List;

public interface VillageLandmarkRepository extends JpaRepository<VillageLandmark, Long> {
    List<VillageLandmark> findByVillageIdOrderByIdAsc(Long villageId);
}
