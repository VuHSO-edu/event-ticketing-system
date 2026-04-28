package hus.vuhso.vuhsocommon.model.response;

public class DropdownResponse {
    private String value;
    private String label;
    private Object data;
    private boolean disabled;
    private String code;

    public DropdownResponse() {}

    public DropdownResponse(String value, String label, String code) {
        this.value = value;
        this.label = label;
        this.code = code;
        this.disabled = false;
    }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }
    public boolean isDisabled() { return disabled; }
    public void setDisabled(boolean disabled) { this.disabled = disabled; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
}
