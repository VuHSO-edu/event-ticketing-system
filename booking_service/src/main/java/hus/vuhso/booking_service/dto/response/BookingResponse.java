package hus.vuhso.booking_service.dto.response;

import hus.vuhso.booking_service.entity.role.BookingStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class BookingResponse {

    private Long id;
    private Long userId;
    private Long eventId;
    private BigDecimal totalAmount;
    private BookingStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private List<BookingItemResponse> items;
}
