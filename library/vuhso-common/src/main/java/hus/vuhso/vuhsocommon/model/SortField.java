package hus.vuhso.vuhsocommon.model;

import hus.vuhso.vuhsocommon.enums.SortDirection;

public class SortField {
    private String field;
    private SortDirection direction = SortDirection.ASC;

    public SortField() {}

    public SortField(String field, SortDirection direction) {
        this.field = field;
        this.direction = direction;
    }

    public String getField() { return field; }
    public void setField(String field) { this.field = field; }
    public SortDirection getDirection() { return direction; }
    public void setDirection(SortDirection direction) { this.direction = direction; }
}
