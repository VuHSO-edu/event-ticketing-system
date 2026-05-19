package hus.vuhso.booking_service.repository;

import hus.vuhso.booking_service.entity.Booking;
import hus.vuhso.booking_service.entity.role.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("SELECT b FROM Booking b WHERE b.status = :status AND b.expiresAt < :now")
    List<Booking> findExpiredPendingBookings(@Param("status") BookingStatus status, @Param("now") LocalDateTime now);

    default List<Booking> findExpiredPendingBookings(LocalDateTime now) {
        return findExpiredPendingBookings(BookingStatus.PENDING, now);
    }

    @Query("SELECT b FROM Booking b LEFT JOIN FETCH b.items WHERE b.id = :id")
    java.util.Optional<Booking> findWithItemsById(@Param("id") Long id);

    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);

    long countByStatus(BookingStatus status);

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b WHERE b.status = :status")
    BigDecimal sumTotalAmountByStatus(@Param("status") BookingStatus status);

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b")
    BigDecimal sumAllTotalAmount();

    List<Booking> findByEventId(Long eventId);

    List<Booking> findByEventIdIn(List<Long> eventIds);

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b WHERE b.eventId IN :eventIds AND b.status = :status")
    BigDecimal sumTotalAmountByEventIdsAndStatus(@Param("eventIds") List<Long> eventIds, @Param("status") BookingStatus status);

    long countByEventIdIn(List<Long> eventIds);

    long countByEventIdInAndStatus(List<Long> eventIds, BookingStatus status);
}
