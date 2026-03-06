package hus.vuhso.booking_service.dto.response;

import hus.vuhso.booking_service.entity.role.BookingStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class BookingSummaryResponse {

    private Long id;
    private Long eventId;
    private BigDecimal totalAmount;
    private BookingStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
}
