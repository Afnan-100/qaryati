package ps.qaryati.population.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ps.qaryati.population.domain.PopulationRecord;

import java.util.List;
import java.util.Optional;

@Repository
public interface PopulationRecordRepository extends JpaRepository<PopulationRecord, Long> {
    
    // جلب السجلات السكانية لقرية معينة مرتبة تنازلياً حسب السنة
    List<PopulationRecord> findByVillageIdOrderByReferenceYearDesc(Long villageId);

    List<PopulationRecord> findByVillageIdAndReferenceYear(Long villageId, Integer referenceYear);

    Optional<PopulationRecord> findByIdAndVillageId(Long id, Long villageId);
}