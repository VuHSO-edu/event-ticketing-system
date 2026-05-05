package hus.vuhso.recommendation_service.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import hus.vuhso.recommendation_service.entity.UserEventInteraction;
import hus.vuhso.recommendation_service.repository.UserEventInteractionRepository;
import hus.vuhso.recommendation_service.service.NotificationTriggerService;
import hus.vuhso.recommendation_service.service.RecommendationEngine;
import hus.vuhso.vuhsocommon.dto.kafka.BookingEventMessage;
import hus.vuhso.vuhsocommon.dto.kafka.NewEventMessage;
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
public class RecommendationConsumer {

    private final UserEventInteractionRepository interactionRepository;
    private final RecommendationEngine recommendationEngine;
    private final NotificationTriggerService notificationTriggerService;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    @KafkaListener(topics = "booking-events", groupId = "recommendation-group")
    public void onBookingEvent(String message,
                               Acknowledgment ack,
                               @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                               @Header(KafkaHeaders.OFFSET) long offset) {

        try {
            BookingEventMessage event = objectMapper.readValue(message, BookingEventMessage.class);

            if (!"PAID".equals(event.getStatus())) {
                ack.acknowledge();
                return;
            }

            interactionRepository.findByUserIdAndEventId(event.getUserId(), event.getEventId())
                    .ifPresentOrElse(
                            existing -> log.debug("Interaction already exists: user={}, event={}",
                                    event.getUserId(), event.getEventId()),
                            () -> {
                                UserEventInteraction interaction = UserEventInteraction.builder()
                                        .userId(event.getUserId())
                                        .eventId(event.getEventId())
                                        .interactionType("BOOKING")
                                        .score(1.0)
                                        .build();
                                interactionRepository.save(interaction);
                                log.info("Recorded booking: user={}, event={}",
                                        event.getUserId(), event.getEventId());
                            }
                    );

            recommendationEngine.invalidateCache(event.getUserId());
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process booking event: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @KafkaListener(topics = "new-events", groupId = "recommendation-group")
    public void onNewEvent(String message,
                           Acknowledgment ack,
                           @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                           @Header(KafkaHeaders.OFFSET) long offset) {

        try {
            NewEventMessage event = objectMapper.readValue(message, NewEventMessage.class);
            log.info("New event: id={}, title={}", event.getEventId(), event.getTitle());

            notificationTriggerService.triggerForNewEvent(event.getEventId(), event.getTitle());
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process new event: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
