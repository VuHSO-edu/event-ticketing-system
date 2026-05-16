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

    public static Specification<Event> buildSpecification(EventFilterRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (request.getSearch() != null && !request.getSearch().isBlank()) {
                String searchPattern = "%" + request.getSearch().toLowerCase() + "%";
                Predicate titleMatch = cb.like(cb.lower(root.get("title")), searchPattern);
                Predicate descMatch = cb.like(cb.lower(root.get("description")), searchPattern);
                predicates.add(cb.or(titleMatch, descMatch));
            }

            if (request.getLocation() != null && !request.getLocation().isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("location")),
                        "%" + request.getLocation().toLowerCase() + "%"));
            }

            if (request.getStatus() != null && !request.getStatus().isBlank()) {
                predicates.add(cb.equal(root.get("eventStatus"), request.getStatus()));
            }

            if (request.getCategory() != null && !request.getCategory().isBlank()) {
                predicates.add(cb.equal(root.get("category"), request.getCategory()));
            }

            if (request.getDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("eventDate"), request.getDateFrom()));
            }

            if (request.getDateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(
                        root.get("eventDate"), request.getDateTo()));
            }

            if (request.getOrganizerId() != null) {
                predicates.add(cb.equal(root.get("organizerId"), request.getOrganizerId()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Event> buildSearchSpecification(EventFilterRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (request.getSearch() != null && !request.getSearch().isBlank()) {
                String searchPattern = "%" + request.getSearch().toLowerCase() + "%";
                Predicate titleMatch = cb.like(cb.lower(root.get("title")), searchPattern);
                Predicate descMatch = cb.like(cb.lower(root.get("description")), searchPattern);
                predicates.add(cb.or(titleMatch, descMatch));
            }

            if (request.getLocation() != null && !request.getLocation().isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("location")),
                        "%" + request.getLocation().toLowerCase() + "%"));
            }

            if (request.getStatus() != null && !request.getStatus().isBlank()) {
                predicates.add(cb.equal(root.get("eventStatus"), request.getStatus()));
            }

            if (request.getCategory() != null && !request.getCategory().isBlank()) {
                predicates.add(cb.equal(root.get("category"), request.getCategory()));
            }

            if (request.getDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("eventDate"), request.getDateFrom()));
            }

            if (request.getDateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(
                        root.get("eventDate"), request.getDateTo()));
            }

            if (request.getOrganizerId() != null) {
                predicates.add(cb.equal(root.get("organizerId"), request.getOrganizerId()));
            }

            query.distinct(true);
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
