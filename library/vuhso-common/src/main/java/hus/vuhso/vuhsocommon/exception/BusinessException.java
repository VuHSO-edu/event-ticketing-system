package hus.vuhso.vuhsocommon.exception;

import java.io.Serial;

public class BusinessException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1234567890123456L;

    private final String code;
    private final int httpStatus;

    public BusinessException(String code, String message, int httpStatus) {
        super(message);
        this.code = code;
        this.httpStatus = httpStatus;
    }

    public BusinessException(String code, String message) {
        this(code, message, 400);
    }

    public BusinessException(String message) {
        this("BUSINESS_ERROR", message, 400);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.code = "BUSINESS_ERROR";
        this.httpStatus = 400;
    }

    public String getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return super.getMessage();
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}
