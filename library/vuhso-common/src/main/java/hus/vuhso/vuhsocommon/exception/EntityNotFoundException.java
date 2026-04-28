package hus.vuhso.vuhsocommon.exception;

import java.io.Serial;

public class EntityNotFoundException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = -3528761867623421L;

    private final String entityName;
    private final Object entityId;

    public EntityNotFoundException(String message) {
        super(message);
        this.entityName = null;
        this.entityId = null;
    }

    public EntityNotFoundException(String entityName, Object entityId) {
        super(entityName + " not found with id: " + entityId);
        this.entityName = entityName;
        this.entityId = entityId;
    }

    public EntityNotFoundException(String message, Throwable cause) {
        super(message, cause);
        this.entityName = null;
        this.entityId = null;
    }

    public String getEntityName() {
        return entityName;
    }

    public Object getEntityId() {
        return entityId;
    }
}
