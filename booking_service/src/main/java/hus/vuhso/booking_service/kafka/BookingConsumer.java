package hus.vuhso.booking_service.kafka;

import hus.vuhso.booking_service.dto.kafka.BookingMessage;
import hus.vuhso.booking_service.entity.Booking;
import hus.vuhso.booking_service.entity.BookingItem;
import hus.vuhso.booking_service.entity.TicketTier;
import hus.vuhso.booking_service.exception.InsufficientTicketsException;
import hus.vuhso.booking_service.repository.BookingItemRepository;
import hus.vuhso.booking_service.repository.IdempotencyRecordRepository;
import hus.vuhso.booking_service.repository.TicketTierRepository;
import hus.vuhso.booking_service.service.IdempotencyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingConsumer {

    private final TicketTierRepository ticketTierRepository;
    private final BookingItemRepository bookingItemRepository;
    private final IdempotencyRecordRepository idempotencyRecordRepository;
    private final BookingPersistenceService bookingPersistenceService;
    private final IdempotencyService idempotencyService;
    private final RedissonClient redissonClient;

    @Value("${app.booking.lock.wait-time-seconds:3}")
    private int lockWaitSeconds;

    @Value("${app.booking.lock.lease-time-seconds:10}")
    private int lockLeaseSeconds;

    @Value("${app.booking.max-retry-per-ticket:3}")
    private int maxRetries;

    @RetryableTopic(
            attempts = "4",
            backoff = @Backoff(delay = 1000, multiplier = 2.0, maxDelay = 8000),
            dltStrategy = DltStrategy.FAIL_ON_ERROR,
            topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE,
            exclude = {
                    DataIntegrityViolationException.class,
                    InsufficientTicketsException.class,
                    IllegalArgumentException.class
            }
    )
    @KafkaListener(
            topics = "${app.kafka.topics.booking-request}",
            groupId = "${spring.kafka.consumer.group-id}",
            concurrency = "2"
    )
    public void consume(BookingMessage message,
                        Acknowledgment ack,
                        @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                        @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("Received [partition={}, offset={}] idempotencyKey={}, ticketTierId={}",
                partition, offset, message.getIdempotencyKey(), message.getPartitionTicketTierId());

        if (idempotencyRecordRepository.existsByIdempotencyKey(message.getIdempotencyKey())) {
            log.info("Duplicate, skipping: idempotencyKey={}", message.getIdempotencyKey());
            ack.acknowledge();
            return;
        }

        idempotencyService.recordInDb(message.getIdempotencyKey(), message.getUserId(), message.getEventId());

        List<Booking> bookings = new ArrayList<>();
        for (BookingMessage.BookingItemMessage item : message.getItems()) {
            Booking booking = processBookingItem(message, item);
            bookings.add(booking);
        }

        Long bookingId = bookings.isEmpty() ? null : bookings.get(0).getId();
        idempotencyService.markCompleted(message.getIdempotencyKey(), bookingId);

        ack.acknowledge();
        log.info("Completed: idempotencyKey={}, bookingIds={}",
                message.getIdempotencyKey(),
                bookings.stream().map(Booking::getId).toList());
    }

    private Booking processBookingItem(BookingMessage message, BookingMessage.BookingItemMessage item) {
        Long ticketTierId = item.getTicketTierId();
        String lockKey = "lock:ticket:tier:" + ticketTierId;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            boolean acquired = lock.tryLock(lockWaitSeconds, lockLeaseSeconds, TimeUnit.SECONDS);
            if (!acquired) {
                log.warn("Could not acquire lock for ticketTierId={}", ticketTierId);
                throw new RuntimeException("Ticket tier busy, retry later");
            }
            log.debug("Lock acquired: {}", lockKey);

            deductWithRetry(ticketTierId, item.getQuantity());

            Booking booking = bookingPersistenceService.persistBooking(
                    message.getIdempotencyKey(),
                    message.getUserId(),
                    message.getEventId(),
                    ticketTierId,
                    item.getQuantity());

            BookingItem bookingItem = BookingItem.builder()
                    .bookingId(booking.getId())
                    .ticketTierId(ticketTierId)
                    .quantity(item.getQuantity())
                    .priceAtBooking(0.0)
                    .build();
            bookingItemRepository.save(bookingItem);

            return booking;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while acquiring lock", e);
        } catch (InsufficientTicketsException e) {
            log.warn("Insufficient tickets for ticketTierId={}: {}", ticketTierId, e.getMessage());
            idempotencyService.markFailed(message.getIdempotencyKey(), "INSUFFICIENT_TICKETS");
            throw e;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.debug("Lock released: {}", lockKey);
            }
        }
    }

    private void deductWithRetry(Long ticketTierId, int quantity) {
        for (int attempt = 0; attempt < maxRetries; attempt++) {
            try {
                TicketTier tier = ticketTierRepository.findById(ticketTierId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Ticket tier not found: " + ticketTierId));

                if (tier.getAvailableQuantity() < quantity) {
                    throw new InsufficientTicketsException(
                            "Available=" + tier.getAvailableQuantity() + ", requested=" + quantity);
                }

                tier.setAvailableQuantity(tier.getAvailableQuantity() - quantity);
                ticketTierRepository.save(tier);
                log.debug("Inventory deducted: ticketTierId={}, deducted={}, remaining={}",
                        ticketTierId, quantity, tier.getAvailableQuantity());
                return;
            } catch (InsufficientTicketsException e) {
                throw e;
            } catch (Exception e) {
                log.warn("Deduct attempt {}/{} failed for ticketTierId={}: {}",
                        attempt + 1, maxRetries, ticketTierId, e.getMessage());
                if (attempt >= maxRetries - 1) {
                    throw new RuntimeException("Failed to deduct after " + maxRetries + " attempts", e);
                }
                try {
                    Thread.sleep(50L * (attempt + 1));
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(ie);
                }
            }
        }
    }

    @KafkaListener(
            topics = "${app.kafka.topics.booking-dlq}",
            groupId = "${spring.kafka.consumer.group-id}-dlq"
    )
    public void consumeDlq(BookingMessage message,
                           @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                           @Header(KafkaHeaders.OFFSET) long offset) {
        log.error("DLQ [partition={}, offset={}]: idempotencyKey={}, ticketTierId={}",
                partition, offset, message.getIdempotencyKey(), message.getPartitionTicketTierId());

        idempotencyRecordRepository.findByIdempotencyKey(message.getIdempotencyKey())
                .ifPresent(record -> {
                    record.setStatus("DEAD_LETTER");
                    idempotencyRecordRepository.save(record);
                });
    }
}
