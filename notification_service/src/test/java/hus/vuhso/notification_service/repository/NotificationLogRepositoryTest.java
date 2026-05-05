package hus.vuhso.notification_service.repository;

import hus.vuhso.notification_service.entity.NotificationLog;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@DisplayName("NotificationLogRepository")
class NotificationLogRepositoryTest {

    @Autowired
    private NotificationLogRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Nested
    @DisplayName("existsByIdempotencyKey")
    class ExistsByIdempotencyKey {

        @Test
        @DisplayName("should return true when key exists")
        void returnsTrueWhenExists() {
            NotificationLog log = NotificationLog.builder()
                    .idempotencyKey("unique-key-1")
                    .userId(1L)
                    .eventId(10L)
                    .eventTitle("Concert")
                    .recipientEmail("user1@test.com")
                    .sentAt(LocalDateTime.now())
                    .status("SENT")
                    .build();
            entityManager.persistAndFlush(log);

            boolean exists = repository.existsByIdempotencyKey("unique-key-1");

            assertThat(exists).isTrue();
        }

        @Test
        @DisplayName("should return false when key does not exist")
        void returnsFalseWhenNotExists() {
            boolean exists = repository.existsByIdempotencyKey("non-existent-key");

            assertThat(exists).isFalse();
        }
    }

    @Nested
    @DisplayName("findByIdempotencyKey")
    class FindByIdempotencyKey {

        @Test
        @DisplayName("should find log by idempotency key")
        void findByKey() {
            NotificationLog log = NotificationLog.builder()
                    .idempotencyKey("find-me")
                    .userId(2L)
                    .eventId(20L)
                    .eventTitle("Jazz Night")
                    .recipientEmail("user2@test.com")
                    .sentAt(LocalDateTime.now())
                    .status("SENT")
                    .build();
            entityManager.persistAndFlush(log);

            Optional<NotificationLog> found = repository.findByIdempotencyKey("find-me");

            assertThat(found).isPresent();
            assertThat(found.get().getUserId()).isEqualTo(2L);
            assertThat(found.get().getEventId()).isEqualTo(20L);
        }

        @Test
        @DisplayName("should return empty optional when key not found")
        void notFoundReturnsEmpty() {
            Optional<NotificationLog> found = repository.findByIdempotencyKey("no-such-key");

            assertThat(found).isEmpty();
        }
    }

    @Nested
    @DisplayName("Save and basic CRUD")
    class SaveAndCrud {

        @Test
        @DisplayName("should persist all fields correctly")
        void persistAllFields() {
            NotificationLog log = NotificationLog.builder()
                    .idempotencyKey("full-save-test")
                    .userId(3L)
                    .eventId(30L)
                    .eventTitle("Rock Festival")
                    .recipientEmail("user3@test.com")
                    .sentAt(LocalDateTime.of(2024, 6, 15, 14, 30))
                    .status("SENT")
                    .build();

            NotificationLog saved = repository.save(log);

            assertThat(saved.getId()).isNotNull();
            assertThat(saved.getIdempotencyKey()).isEqualTo("full-save-test");
            assertThat(saved.getUserId()).isEqualTo(3L);
            assertThat(saved.getEventId()).isEqualTo(30L);
            assertThat(saved.getEventTitle()).isEqualTo("Rock Festival");
            assertThat(saved.getRecipientEmail()).isEqualTo("user3@test.com");
            assertThat(saved.getSentAt()).isEqualTo(LocalDateTime.of(2024, 6, 15, 14, 30));
            assertThat(saved.getStatus()).isEqualTo("SENT");
        }

        @Test
        @DisplayName("should persist FAILED status with error message")
        void persistFailedStatus() {
            NotificationLog log = NotificationLog.builder()
                    .idempotencyKey("fail-log-1")
                    .userId(4L)
                    .eventId(40L)
                    .eventTitle("Pop Concert")
                    .recipientEmail("user4@test.com")
                    .sentAt(LocalDateTime.now())
                    .status("FAILED")
                    .errorMessage("SMTP timeout")
                    .build();

            NotificationLog saved = repository.save(log);

            assertThat(saved.getStatus()).isEqualTo("FAILED");
            assertThat(saved.getErrorMessage()).isEqualTo("SMTP timeout");
        }
    }
}
