package ps.qaryati.community;

import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ps.qaryati.community.CommunityController.Category;
import ps.qaryati.community.CommunityController.CreateItem;
import ps.qaryati.shared.config.AuditContext;
import ps.qaryati.shared.exception.ResourceNotFoundException;
import ps.qaryati.village.repository.VillageRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommunityService {

    private static final String FIELDS = "id, category, name, description, source_id, created_at";
    private static final RowMapper<Item> ITEM = (row, index) -> new Item(
            row.getLong("id"), Category.valueOf(row.getString("category")),
            row.getString("name"), row.getString("description"),
            row.getObject("source_id", Long.class), row.getObject("created_at", OffsetDateTime.class));

    private final JdbcTemplate jdbc;
    private final VillageRepository villages;
    private final AuditContext audit;

    public List<Item> list(Long villageId, Category category) {
        if (!villages.existsById(villageId)) {
            throw new ResourceNotFoundException("Village", villageId);
        }
        String query = "select " + FIELDS + " from village_community_item where village_id = ?";
        if (category == null) {
            return jdbc.query(query + " order by category, id", ITEM, villageId);
        }
        return jdbc.query(query + " and category = ? order by id", ITEM, villageId, category.name());
    }

    @Transactional
    public Item add(Long villageId, CreateItem request) {
        villages.findForPopulationWrite(villageId)
                .orElseThrow(() -> new ResourceNotFoundException("Village", villageId));
        audit.bindActor();
        audit.bindCitation(request.sourceId());
        return jdbc.queryForObject("""
                insert into village_community_item (village_id, category, name, description, source_id)
                values (?, ?, ?, ?, ?) returning
                """ + FIELDS, ITEM, villageId, request.category().name(), request.name().strip(),
                request.description(), request.sourceId());
    }

    public record Item(Long id, Category category, String name, String description, Long sourceId,
                       OffsetDateTime createdAt) {}
}
