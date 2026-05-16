package hus.vuhso.event_catalog_service.entity.role;

public enum PublishStatus {
    DRAFT,
    SCHEDULED,
    PUBLISHED;

    public static PublishStatus fromString(String value) {
        return PublishStatus.valueOf(value.toUpperCase());
    }
}
