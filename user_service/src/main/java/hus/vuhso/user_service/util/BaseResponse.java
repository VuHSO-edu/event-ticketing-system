package hus.vuhso.user_service.util;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class BaseResponse<T> {

    private boolean success;
    private String message;
    private String code;
    private T data;
    private LocalDateTime timestamp;

    public BaseResponse() {
        this.timestamp = LocalDateTime.now();
    }
    public BaseResponse(boolean success, String message, String code, T data) {
        this.success = success;
        this.message = message;
        this.code = code;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    public static <T> BaseResponse<T> success(T data) {
        return new BaseResponse<>(true, "Success", "200", data);
    }

    public static <T> BaseResponse<T> success(String message, T data) {
        return new BaseResponse<>(true, message, "200", data);
    }

    public static <T> BaseResponse<T> error(String code, String message) {
        return new BaseResponse<>(false, message, code, null);
    }

}
