package hus.vuhso.booking_service.dto.response;

import hus.vuhso.booking_service.entity.role.BookingStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class PaymentResponse {

    private Long bookingId;
    private String transactionId;
    private BigDecimal amount;
    private BookingStatus status;
    private LocalDateTime paidAt;
}
