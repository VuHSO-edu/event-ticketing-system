package hus.vuhso.recommendation_service.service;

import hus.vuhso.recommendation_service.repository.UserEmailRepository;
import hus.vuhso.recommendation_service.repository.UserEventInteractionRepository;
import hus.vuhso.vuhsocommon.dto.kafka.NotificationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationTriggerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final StringRedisTemplate redisTemplate;
    private final UserEventInteractionRepository interactionRepository;
    private final UserEmailRepository userEmailRepository;

    private static final String NOTIFY_PREFIX = "notify:triggered:";
    private static final Duration NOTIFY_TTL = Duration.ofDays(7);

    public void triggerForNewEvent(Long newEventId, String eventTitle) {
        List<Long> allUserIds = interactionRepository.findDistinctUserIds();

        if (allUserIds.isEmpty()) {
            log.info("No users to notify for eventId={}", newEventId);
            return;
        }

        Set<Long> userIdsWithRoleUser = new HashSet<>(userEmailRepository.findUserIdsByRole("USER"));
        allUserIds.removeIf(userId -> !userIdsWithRoleUser.contains(userId));

        if (allUserIds.isEmpty()) {
            log.info("No USER-role users to notify for eventId={}", newEventId);
            return;
        }

        int sent = 0;
        int skipped = 0;

        for (Long userId : allUserIds) {
            String notifyKey = NOTIFY_PREFIX + userId + ":" + newEventId;
            Boolean alreadySent = redisTemplate.hasKey(notifyKey);
            if (Boolean.TRUE.equals(alreadySent)) {
                skipped++;
                continue;
            }

            String userEmail = userEmailRepository.findEmailById(userId)
                    .orElse("unknown@" + userId + ".local");

            String idempotencyKey = "notify:" + UUID.randomUUID();
            NotificationMessage msg = NotificationMessage.builder()
                    .idempotencyKey(idempotencyKey)
                    .userId(userId)
                    .userEmail(userEmail)
                    .eventId(newEventId)
                    .eventTitle(eventTitle != null ? eventTitle : "Event #" + newEventId)
                    .reason("NEW_EVENT")
                    .timestamp(Instant.now())
                    .build();

            kafkaTemplate.send("notification-requests", userId.toString(), msg);
            redisTemplate.opsForValue().set(notifyKey, idempotencyKey, NOTIFY_TTL);
            sent++;
        }

        log.info("New event {}: sent={} notifications, skipped={}", newEventId, sent, skipped);
    }
}
