package hus.vuhso.vuhsocommon.model.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiError {
    private int status;
    private String code;
    private String message;
    private String detail;

    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss")
    private LocalDateTime timestamp = LocalDateTime.now();

    private String path;
    private List<FieldError> errors;

    public ApiError() {
        this.timestamp = LocalDateTime.now();
        this.errors = new ArrayList<>();
    }

    public ApiError(int status, String code, String message, String detail, LocalDateTime timestamp, String path, List<FieldError> errors) {
        this.status = status;
        this.code = code;
        this.message = message;
        this.detail = detail;
        this.timestamp = timestamp;
        this.path = path;
        this.errors = errors != null ? errors : new ArrayList<>();
    }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public List<FieldError> getErrors() { return errors; }
    public void setErrors(List<FieldError> errors) { this.errors = errors; }

    public static ApiError of(String message) {
        ApiError error = new ApiError();
        error.setMessage(message);
        return error;
    }

    public static ApiError of(int status, String code, String message) {
        ApiError error = new ApiError();
        error.setStatus(status);
        error.setCode(code);
        error.setMessage(message);
        return error;
    }

    public static ApiError validation(String message) {
        return of(400, "VALIDATION_ERROR", message);
    }

    public static ApiError notFound(String entity, Object id) {
        ApiError error = new ApiError();
        error.setStatus(404);
        error.setCode("NOT_FOUND");
        error.setMessage(entity + " not found with id: " + id);
        return error;
    }

    public static ApiError conflict(String message) {
        return of(409, "CONFLICT", message);
    }

    public static ApiError forbidden(String message) {
        return of(403, "FORBIDDEN", message);
    }

    public static ApiError unauthorized(String message) {
        return of(401, "UNAUTHORIZED", message);
    }

    public static ApiError internal(String message) {
        return of(500, "INTERNAL_SERVER_ERROR", message);
    }

    public static class FieldError {
        private String field;
        private String message;
        private Object rejectedValue;

        public FieldError() {}

        public FieldError(String field, String message, Object rejectedValue) {
            this.field = field;
            this.message = message;
            this.rejectedValue = rejectedValue;
        }

        public String getField() { return field; }
        public void setField(String field) { this.field = field; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public Object getRejectedValue() { return rejectedValue; }
        public void setRejectedValue(Object rejectedValue) { this.rejectedValue = rejectedValue; }
    }
}
