package hus.vuhso.booking_service.service;

import hus.vuhso.booking_service.dto.response.BookingStatusResponse;
import hus.vuhso.booking_service.entity.IdempotencyRecord;
import hus.vuhso.booking_service.exception.DuplicateBookingException;
import hus.vuhso.booking_service.repository.IdempotencyRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class IdempotencyService {

    private final StringRedisTemplate redisTemplate;
    private final IdempotencyRecordRepository idempotencyRecordRepository;

    private static final String IDEMPOTENCY_PREFIX = "idempotency:";
    private static final String STATUS_PREFIX = "status:";
    private static final Duration IDEMPOTENCY_TTL = Duration.ofMinutes(5);

    public boolean isDuplicate(String idempotencyKey) {
        String key = IDEMPOTENCY_PREFIX + idempotencyKey;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    public void markProcessing(String idempotencyKey, Long userId) {
        String key = IDEMPOTENCY_PREFIX + idempotencyKey;
        Boolean set = redisTemplate.opsForValue()
                .setIfAbsent(key, "PROCESSING", IDEMPOTENCY_TTL);
        if (!Boolean.TRUE.equals(set)) {
            throw new DuplicateBookingException(
                    "Duplicate request: " + idempotencyKey);
        }
        redisTemplate.opsForValue().set(
                STATUS_PREFIX + idempotencyKey, "PROCESSING", Duration.ofMinutes(10));
    }

    public void markCompleted(String idempotencyKey, Long bookingId) {
        String statusKey = STATUS_PREFIX + idempotencyKey;
        redisTemplate.opsForValue().set(statusKey, "COMPLETED", Duration.ofMinutes(10));

        IdempotencyRecord record = idempotencyRecordRepository
                .findByIdempotencyKey(idempotencyKey)
                .orElse(null);
        if (record != null) {
            record.setStatus("COMPLETED");
            record.setBookingId(bookingId);
            idempotencyRecordRepository.save(record);
        }
    }

    public void markFailed(String idempotencyKey, String reason) {
        String statusKey = STATUS_PREFIX + idempotencyKey;
        redisTemplate.opsForValue().set(statusKey, "FAILED:" + reason, Duration.ofMinutes(10));

        IdempotencyRecord record = idempotencyRecordRepository
                .findByIdempotencyKey(idempotencyKey)
                .orElse(null);
        if (record != null) {
            record.setStatus("FAILED:" + reason);
            idempotencyRecordRepository.save(record);
        }
    }

    public void recordInDb(String idempotencyKey, Long userId, Long eventId) {
        IdempotencyRecord record = IdempotencyRecord.builder()
                .idempotencyKey(idempotencyKey)
                .userId(userId)
                .eventId(eventId)
                .status("PROCESSING")
                .createdAt(LocalDateTime.now())
                .build();
        idempotencyRecordRepository.save(record);
    }

    public BookingStatusResponse getStatus(String idempotencyKey) {
        String statusKey = STATUS_PREFIX + idempotencyKey;
        String status = redisTemplate.opsForValue().get(statusKey);

        if (status != null) {
            return BookingStatusResponse.builder()
                    .idempotencyKey(idempotencyKey)
                    .status(status)
                    .build();
        }

        return idempotencyRecordRepository.findByIdempotencyKey(idempotencyKey)
                .map(record -> BookingStatusResponse.builder()
                        .idempotencyKey(idempotencyKey)
                        .status(record.getStatus())
                        .bookingId(record.getBookingId())
                        .build())
                .orElse(BookingStatusResponse.builder()
                        .idempotencyKey(idempotencyKey)
                        .status("NOT_FOUND")
                        .message("No record found for this idempotency key")
                        .build());
    }
}
