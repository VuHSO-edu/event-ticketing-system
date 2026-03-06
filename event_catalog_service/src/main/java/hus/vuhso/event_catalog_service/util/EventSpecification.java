package hus.vuhso.event_catalog_service.util;

import hus.vuhso.event_catalog_service.dto.request.EventFilterRequest;
import hus.vuhso.event_catalog_service.entity.Event;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class EventSpecification {

    private EventSpecification() {
    }

    /**
     * Build a JPA Specification dynamically based on the provided filter fields.
     * Only non-null fields will be included in the WHERE clause.
     */
    public static Specification<Event> buildSpecification(EventFilterRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Filter by location (case-insensitive LIKE)
            if (request.getLocation() != null && !request.getLocation().isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("location")),
                        "%" + request.getLocation().toLowerCase() + "%"));
            }

            // Filter by date range — from
            if (request.getDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("enventDate"), request.getDateFrom()));
            }

            // Filter by date range — to
            if (request.getDateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(
                        root.get("enventDate"), request.getDateTo()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
