package hus.vuhso.event_catalog_service.repository;

import hus.vuhso.event_catalog_service.entity.Event;
import hus.vuhso.event_catalog_service.entity.role.PublishStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long>,
        JpaSpecificationExecutor<Event> {

    List<Event> findByPublishStatusAndPublishAtBefore(PublishStatus publishStatus, LocalDateTime publishAt);
}
