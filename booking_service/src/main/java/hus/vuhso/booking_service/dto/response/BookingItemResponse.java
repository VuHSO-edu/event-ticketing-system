package hus.vuhso.booking_service.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BookingItemResponse {

    private Long id;
    private Long ticketTierId;
    private Integer quantity;
    private Double priceAtBooking;
    private Double subtotal;
}
