package hus.vuhso.notification_service.service;

import hus.vuhso.notification_service.entity.NotificationLog;
import hus.vuhso.notification_service.repository.NotificationLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("EmailSenderService")
class EmailSenderServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private NotificationLogRepository notificationLogRepository;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOps;

    @InjectMocks
    private EmailSenderService emailSenderService;

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
    }

    @Nested
    @DisplayName("Send notification")
    class SendNotification {

        @Test
        @DisplayName("should send email and log success")
        void sendEmailSuccessfully() {
            when(redisTemplate.hasKey(anyString())).thenReturn(false);
            when(notificationLogRepository.existsByIdempotencyKey(anyString())).thenReturn(false);

            boolean sent = emailSenderService.sendNotification(
                    "key-123", 1L, "user1@test.com", 10L, "Rock Concert");

            assertThat(sent).isTrue();

            ArgumentCaptor<SimpleMailMessage> mailCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
            verify(mailSender).send(mailCaptor.capture());
            SimpleMailMessage msg = mailCaptor.getValue();
            assertThat(msg.getTo()).containsExactly("user1@test.com");
            assertThat(msg.getSubject()).contains("Rock Concert");

            ArgumentCaptor<NotificationLog> logCaptor = ArgumentCaptor.forClass(NotificationLog.class);
            verify(notificationLogRepository).save(logCaptor.capture());
            NotificationLog log = logCaptor.getValue();
            assertThat(log.getStatus()).isEqualTo("SENT");
            assertThat(log.getUserId()).isEqualTo(1L);
            assertThat(log.getEventId()).isEqualTo(10L);
            assertThat(log.getIdempotencyKey()).isEqualTo("key-123");

            verify(valueOps).set(anyString(), eq("key-123"), any());
        }

        @Test
        @DisplayName("should skip duplicate via Redis check (Layer 1)")
        void skipDuplicateRedis() {
            when(redisTemplate.hasKey("notify:sent:1:10")).thenReturn(true);

            boolean sent = emailSenderService.sendNotification(
                    "key-456", 1L, "user1@test.com", 10L, "Event Title");

            assertThat(sent).isFalse();
            verify(mailSender, never()).send(any(SimpleMailMessage.class));
            verify(notificationLogRepository, never()).save(any());
        }

        @Test
        @DisplayName("should skip duplicate via DB check (Layer 2)")
        void skipDuplicateDB() {
            when(redisTemplate.hasKey(anyString())).thenReturn(false);
            when(notificationLogRepository.existsByIdempotencyKey("key-789")).thenReturn(true);

            boolean sent = emailSenderService.sendNotification(
                    "key-789", 2L, "user2@test.com", 20L, "Jazz Night");

            assertThat(sent).isFalse();
            verify(mailSender, never()).send(any(SimpleMailMessage.class));
        }
    }

    @Nested
    @DisplayName("Failure handling")
    class FailureHandling {

        @Test
        @DisplayName("should log FAILED status when email sending throws exception")
        void logFailureOnException() {
            when(redisTemplate.hasKey(anyString())).thenReturn(false);
            when(notificationLogRepository.existsByIdempotencyKey(anyString())).thenReturn(false);
            doThrow(new RuntimeException("SMTP connection refused"))
                    .when(mailSender).send(any(SimpleMailMessage.class));

            assertThrows(RuntimeException.class, () -> {
                emailSenderService.sendNotification(
                        "key-fail", 1L, "user1@test.com", 10L, "Event");
            });

            ArgumentCaptor<NotificationLog> logCaptor = ArgumentCaptor.forClass(NotificationLog.class);
            verify(notificationLogRepository).save(logCaptor.capture());
            NotificationLog log = logCaptor.getValue();
            assertThat(log.getStatus()).isEqualTo("FAILED");
            assertThat(log.getErrorMessage()).contains("SMTP connection refused");
        }
    }
}
