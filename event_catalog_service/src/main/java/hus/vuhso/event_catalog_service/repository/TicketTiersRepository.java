package hus.vuhso.event_catalog_service.repository;

import hus.vuhso.event_catalog_service.entity.TicketTiers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketTiersRepository extends JpaRepository<TicketTiers, Long> {

    List<TicketTiers> findByEventId(Long eventId);

    List<TicketTiers> findByEventIdIn(List<Long> eventIds);
}
