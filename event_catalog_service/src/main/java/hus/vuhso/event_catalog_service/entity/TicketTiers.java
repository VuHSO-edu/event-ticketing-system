package hus.vuhso.event_catalog_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ticket_tiers")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class TicketTiers {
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
}
