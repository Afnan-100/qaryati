package ps.qaryati.population.application;

import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PopulationQualityTests {

    @Test
    void detectsDifferentValuesForTheSameYear() {
        assertFalse(PopulationService.hasConflict(Set.of(0L)));
        assertTrue(PopulationService.hasConflict(Set.of(0L, 850L)));
    }
}
