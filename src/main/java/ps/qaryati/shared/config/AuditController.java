package ps.qaryati.shared.config;

import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/audit")
@RequiredArgsConstructor
public class AuditController {

    private final JdbcTemplate jdbc;

    @GetMapping
    public List<AuditEvent> latest() {
        return jdbc.query("""
                SELECT id, table_name, record_id, operation, actor, changed_at, source_id,
                       before_data::text, after_data::text
                FROM audit_event ORDER BY id DESC LIMIT 100
                """, (row, index) -> new AuditEvent(
                row.getLong(1), row.getString(2), row.getLong(3), row.getString(4),
                row.getString(5), row.getObject(6, OffsetDateTime.class),
                row.getObject(7, Long.class), row.getString(8), row.getString(9)));
    }

    public record AuditEvent(long id, String tableName, long recordId, String operation,
                             String actor, OffsetDateTime changedAt, Long sourceId, String beforeData,
                             String afterData) {}
}
