package hus.vuhso.booking_service.exception;

import hus.vuhso.booking_service.util.BaseResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(DuplicateBookingException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public BaseResponse<Void> handleDuplicate(DuplicateBookingException e) {
        return BaseResponse.error("DUPLICATE", e.getMessage());
    }

    @ExceptionHandler(InsufficientTicketsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public BaseResponse<Void> handleInsufficient(InsufficientTicketsException e) {
        return BaseResponse.error("INSUFFICIENT_TICKETS", e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public BaseResponse<Void> handleBadArgument(IllegalArgumentException e) {
        return BaseResponse.error("BAD_REQUEST", e.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public BaseResponse<Void> handleRuntime(RuntimeException e) {
        log.error("Unexpected error", e);
        return BaseResponse.error("INTERNAL_ERROR", "Internal server error");
    }
}
