package hus.vuhso.vuhsocommon.model.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import hus.vuhso.vuhsocommon.constants.DateTimeConstants;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private int status;
    private String requestId;
    @JsonFormat(pattern = DateTimeConstants.FORMAT_DATE_TIME_SLASH_24H)
    private LocalDateTime timestamp = LocalDateTime.now();
    private Long startTime;
    private Long endTime;
    private Long duration;
    private String message;
    private String path;
    private T data;
    private Object error;

    public ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public Long getStartTime() { return startTime; }
    public void setStartTime(Long startTime) { this.startTime = startTime; }
    public Long getEndTime() { return endTime; }
    public void setEndTime(Long endTime) { this.endTime = endTime; }
    public Long getDuration() { return duration; }
    public void setDuration(Long duration) { this.duration = duration; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
    public Object getError() { return error; }
    public void setError(Object error) { this.error = error; }
}
