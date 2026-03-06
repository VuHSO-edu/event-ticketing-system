package hus.vuhso.booking_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "booking_items")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_id", nullable = false)
    private Long bookingId;

    @Column(name = "ticket_tier_id", nullable = false)
    private Long ticketTierId;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "price_at_booking", nullable = false)
    private Double priceAtBooking;
}
