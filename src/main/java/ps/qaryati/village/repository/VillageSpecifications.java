package ps.qaryati.village.repository;

import org.hibernate.query.criteria.HibernateCriteriaBuilder;
import org.springframework.data.jpa.domain.Specification;
import ps.qaryati.village.api.dto.VillageFilter;
import ps.qaryati.village.domain.Village;
import ps.qaryati.village.domain.VillageName;

public class VillageSpecifications {

    public static Specification<Village> withFilter(VillageFilter filter) {
        return (root, query, cb) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();

            if (filter.q() != null && !filter.q().isBlank()) {
                String searchPattern = "%" + filter.q().toLowerCase() + "%";
                var matchingNames = query.subquery(Long.class);
                var name = matchingNames.from(VillageName.class);
                matchingNames.select(name.get("village").get("id"))
                        .where(cb.like(cb.lower(name.get("name")), searchPattern));

                var matchingVillages = query.subquery(Long.class);
                var village = matchingVillages.from(Village.class);
                matchingVillages.select(village.get("id")).where(cb.or(
                        cb.like(cb.lower(village.get("currentNameAr")), searchPattern),
                        cb.like(cb.lower(village.get("currentNameEn")), searchPattern),
                        cb.like(cb.lower(village.get("nameOrigin")), searchPattern)
                ));

                var matchingIds = ((HibernateCriteriaBuilder) cb).union(matchingVillages, matchingNames);
                predicates.add(root.get("id").in(matchingIds));
            }

            if (filter.governorate() != null && !filter.governorate().isBlank()) {
                predicates.add(cb.equal(root.get("governorate"), filter.governorate()));
            }

            if (filter.status() != null) {
                predicates.add(cb.equal(root.get("status"), filter.status()));
            }

            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
    }
}