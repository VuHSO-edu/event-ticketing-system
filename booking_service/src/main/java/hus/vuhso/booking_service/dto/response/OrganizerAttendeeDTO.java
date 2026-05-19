package hus.vuhso.booking_service.dto.response;

import hus.vuhso.booking_service.entity.role.BookingStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class OrganizerAttendeeDTO {

    private Long bookingId;
    private Long userId;
    private String userName;
    private String email;
    private BookingStatus status;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
    private String ticketInfo;
}
