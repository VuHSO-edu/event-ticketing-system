package hus.vuhso.event_catalog_service.entity;

import hus.vuhso.event_catalog_service.entity.role.EventStatus;
import hus.vuhso.event_catalog_service.entity.role.PublishStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "events")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", nullable = false)
    private String description;

    @Column(name = "location", nullable = false)
    private String location;

    @Column(name = "event_date", nullable = false)
    private LocalDateTime eventDate;

    @Column(name = "event_status", nullable = false)
    @Enumerated(EnumType.STRING)
    private EventStatus eventStatus;

    @Column(name = "publish_at")
    private LocalDateTime publishAt;

    @Column(name = "publish_status", length = 20, columnDefinition = "VARCHAR(20) DEFAULT 'PUBLISHED'")
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private PublishStatus publishStatus = PublishStatus.PUBLISHED;

    @Column(name = "category", length = 100, columnDefinition = "VARCHAR(100) DEFAULT NULL")
    private String category;

    @Column(name = "currency", length = 10, columnDefinition = "VARCHAR(10) DEFAULT 'USD'")
    @Builder.Default
    private String currency = "USD";

    @Column(name = "file_id")
    private Long fileId;

    @Column(name = "organizer_id")
    private Long organizerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_id", insertable = false, updatable = false)
    private ResFile file;
}
