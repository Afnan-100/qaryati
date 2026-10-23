package ps.qaryati.village.repository;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import ps.qaryati.village.api.dto.VillageFilter;
import ps.qaryati.village.domain.Village;

import java.util.ArrayList;
import java.util.List;

public final class VillageSpecifications {

    private VillageSpecifications() {
    }

    public static Specification<Village> fromFilter(VillageFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.q() != null && !filter.q().isBlank()) {
                String pattern = "%" + filter.q().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("currentNameAr")), pattern),
                        cb.like(cb.lower(root.get("currentNameEn")), pattern),
                        cb.like(cb.lower(root.get("nameOrigin")), pattern)
                ));
            }

            if (filter.governorate() != null && !filter.governorate().isBlank()) {
                predicates.add(cb.equal(root.get("governorate"), filter.governorate()));
            }

            if (filter.status() != null) {
                predicates.add(cb.equal(root.get("status"), filter.status()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}