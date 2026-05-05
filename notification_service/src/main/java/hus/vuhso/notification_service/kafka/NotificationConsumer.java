package hus.vuhso.notification_service.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import hus.vuhso.notification_service.service.EmailSenderService;
import hus.vuhso.vuhsocommon.dto.kafka.NotificationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final EmailSenderService emailSenderService;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    @KafkaListener(
            topics = "notification-requests",
            groupId = "notification-group",
            concurrency = "2"
    )
    public void consume(String message,
                        Acknowledgment ack,
                        @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                        @Header(KafkaHeaders.OFFSET) long offset) {

        try {
            NotificationMessage msg = objectMapper.readValue(message, NotificationMessage.class);

            log.info("Notification received [partition={}, offset={}]: user={}, event={}",
                    partition, offset, msg.getUserId(), msg.getEventId());

            boolean sent = emailSenderService.sendNotification(
                    msg.getIdempotencyKey(),
                    msg.getUserId(),
                    msg.getUserEmail(),
                    msg.getEventId(),
                    msg.getEventTitle() != null ? msg.getEventTitle() : "Event #" + msg.getEventId()
            );

            if (sent) {
                log.info("Notification sent: user={}, event={}", msg.getUserId(), msg.getEventId());
            }

            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process notification: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
