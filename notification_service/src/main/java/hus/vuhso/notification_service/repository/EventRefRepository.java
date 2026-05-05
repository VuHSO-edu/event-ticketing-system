package hus.vuhso.notification_service.repository;

import hus.vuhso.notification_service.entity.EventRef;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EventRefRepository extends JpaRepository<EventRef, Long> {

    @Query("SELECT e.fileId FROM EventRef e WHERE e.id = :eventId")
    Optional<Long> findFileIdByEventId(Long eventId);
}
