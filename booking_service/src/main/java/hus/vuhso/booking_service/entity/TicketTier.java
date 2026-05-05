package hus.vuhso.booking_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Mirror of the ticket_tiers table from event_catalog_service.
 * Shared database — this service reads/writes directly via JPA.
 * Pessimistic locking (SELECT FOR UPDATE) is applied via @Lock in the
 * repository.
 */
@Entity
@Table(name = "ticket_tiers")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TicketTier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "tier_name", nullable = false)
    private String tierName;

    @Column(name = "price", nullable = false)
    private Double price;

    @Column(name = "quantity_per_ticket", nullable = false)
    private Integer totalQuantity;

    @Column(name = "available_quantity", nullable = false)
    private Integer availableQuantity;

    @Version
    @Column(name = "version")
    private Integer version;
}
