package ps.qaryati.population.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ps.qaryati.population.domain.Source;

@Repository
public interface SourceRepository extends JpaRepository<Source, Long> {
}