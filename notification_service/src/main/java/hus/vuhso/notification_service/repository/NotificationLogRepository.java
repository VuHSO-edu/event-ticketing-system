package hus.vuhso.notification_service.repository;

import hus.vuhso.notification_service.entity.NotificationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {

    boolean existsByIdempotencyKey(String idempotencyKey);

    Optional<NotificationLog> findByIdempotencyKey(String idempotencyKey);
}
