package ps.qaryati.history.application;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class VillageHistoryAudit {

    enum Action {
        OVERVIEW_CREATED, OVERVIEW_UPDATED, EVENT_CREATED, LANDMARK_CREATED, HERITAGE_CREATED
    }

    private final JdbcTemplate jdbcTemplate;

    void record(Long villageId, Action action, Long recordId) {
        String actor = SecurityContextHolder.getContext().getAuthentication().getName();
        jdbcTemplate.update("""
                INSERT INTO village_history_audit (village_id, action, record_id, changed_by)
                VALUES (?, ?, ?, ?)
                """, villageId, action.name(), recordId, actor);
    }
}
