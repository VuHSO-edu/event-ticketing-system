package hus.vuhso.event_catalog_service.entity.role;

public enum EventStatus {
    DRAFT, PUBLISHED, CANCELLED;

    public static EventStatus fromString(String value) {
        return EventStatus.valueOf(value.toUpperCase());
    }
}
