package hus.vuhso.booking_service.kafka;

import hus.vuhso.booking_service.dto.kafka.BookingMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.booking-request}")
    private String bookingRequestTopic;

    public CompletableFuture<SendResult<String, Object>> send(BookingMessage message) {
        String partitionKey = String.valueOf(message.getPartitionTicketTierId());

        ProducerRecord<String, Object> record = new ProducerRecord<>(
                bookingRequestTopic,
                null,
                System.currentTimeMillis(),
                partitionKey,
                message
        );

        record.headers().add("idempotency-key",
                message.getIdempotencyKey().getBytes());
        record.headers().add("user-id",
                String.valueOf(message.getUserId()).getBytes());

        log.debug("Producing: idempotencyKey={}, partitionKey={}",
                message.getIdempotencyKey(), partitionKey);

        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(record);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to send: idempotencyKey={}, error={}",
                        message.getIdempotencyKey(), ex.getMessage());
            } else {
                RecordMetadata meta = result.getRecordMetadata();
                log.info("Sent: idempotencyKey={}, topic={}, partition={}, offset={}",
                        message.getIdempotencyKey(),
                        meta.topic(), meta.partition(), meta.offset());
            }
        });

        return future;
    }
}
