package hus.vuhso.booking_service.kafka;

import hus.vuhso.vuhsocommon.dto.kafka.BookingEventMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.booking-event:booking-events}")
    private String topic;

    public void sendBookingPaid(Long bookingId, Long userId, Long eventId) {
        BookingEventMessage message = BookingEventMessage.builder()
                .idempotencyKey("booking-paid-" + bookingId)
                .bookingId(bookingId)
                .userId(userId)
                .eventId(eventId)
                .status("PAID")
                .timestamp(Instant.now())
                .build();

        kafkaTemplate.send(topic, userId.toString(), message);
        log.info("Booking event emitted: bookingId={}, userId={}, eventId={}",
                bookingId, userId, eventId);
    }
}
