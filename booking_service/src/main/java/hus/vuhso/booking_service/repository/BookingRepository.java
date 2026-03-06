package hus.vuhso.booking_service.repository;

import hus.vuhso.booking_service.entity.Booking;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {


    @EntityGraph(attributePaths = { "items" })
    Optional<Booking> findWithItemsById(Long id);

    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);
}
