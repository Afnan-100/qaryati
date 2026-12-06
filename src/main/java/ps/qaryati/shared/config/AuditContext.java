package ps.qaryati.shared.config;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuditContext {

    private final JdbcTemplate jdbc;
    private final ps.qaryati.population.repository.SourceRepository sources;

    public void bindCitation(Long sourceId) {
        if (sourceId != null) {
            if (!sources.existsById(sourceId)) {
                throw new ps.qaryati.shared.exception.ResourceNotFoundException("Source", sourceId);
            }
            jdbc.queryForObject("select set_config('qaryati.source_id', ?, true)",
                    String.class, sourceId.toString());
        }
    }

    // Bind the actor to the current transaction, including database cascades.
    public void bindActor() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        String actor = authentication != null && authentication.isAuthenticated()
                ? authentication.getName() : "system";
        jdbc.queryForObject("select set_config('qaryati.actor', ?, true)", String.class, actor);
    }
}
