package ps.qaryati.village.repository;

import org.springframework.data.jpa.domain.Specification;
import ps.qaryati.village.api.dto.VillageFilter;
import ps.qaryati.village.domain.Village;

public class VillageSpecifications {

    public static Specification<Village> withFilter(VillageFilter filter) {
        return (root, query, cb) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();

            if (filter.q() != null && !filter.q().isBlank()) {
                String searchPattern = "%" + filter.q().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("currentNameAr")), searchPattern),
                        cb.like(cb.lower(root.get("currentNameEn")), searchPattern),
                        cb.like(cb.lower(root.get("nameOrigin")), searchPattern)
                ));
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