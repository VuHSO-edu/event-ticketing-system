package hus.vuhso.booking_service.dto.kafka;

import hus.vuhso.booking_service.dto.request.BookingItemRequest;
import hus.vuhso.booking_service.dto.request.BookingRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    private String idempotencyKey;
    private Long userId;
    private Long eventId;
    private Long partitionTicketTierId;
    private List<BookingItemMessage> items;
    private Instant requestTimestamp;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookingItemMessage implements Serializable {
        private static final long serialVersionUID = 1L;
        private Long ticketTierId;
        private Integer quantity;
    }

    public static BookingMessage from(BookingRequest request, Long userId, String idempotencyKey) {
        List<BookingItemMessage> items = request.getItems().stream()
                .map(item -> BookingItemMessage.builder()
                        .ticketTierId(item.getTicketTierId())
                        .quantity(item.getQuantity())
                        .build())
                .toList();

        Long partitionKey = items.isEmpty() ? null : items.get(0).getTicketTierId();

        return BookingMessage.builder()
                .idempotencyKey(idempotencyKey)
                .userId(userId)
                .eventId(request.getEventId())
                .partitionTicketTierId(partitionKey)
                .items(items)
                .requestTimestamp(Instant.now())
                .build();
    }
}
