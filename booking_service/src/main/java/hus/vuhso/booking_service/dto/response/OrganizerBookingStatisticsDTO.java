package hus.vuhso.booking_service.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
public class OrganizerBookingStatisticsDTO {

    private long totalBookings;
    private long paidBookings;
    private long pendingBookings;
    private long cancelledBookings;
    private long expiredBookings;
    private BigDecimal totalRevenue;
    private Map<String, Long> bookingsByEvent;
    private Map<String, Long> bookingsByDay;
    private Map<String, BigDecimal> revenueByEvent;
}
