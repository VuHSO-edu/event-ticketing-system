package hus.vuhso.event_catalog_service.dto.response;

import hus.vuhso.event_catalog_service.entity.role.EventStatus;
import hus.vuhso.event_catalog_service.entity.role.PublishStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class EventDetailResponse {

    private Long id;
    private String title;
    private String description;
    private String location;
    private LocalDateTime eventDate;
    private EventStatus eventStatus;
    private LocalDateTime publishAt;
    private PublishStatus publishStatus;
    private String category;
    private String currency;
    private Long fileId;
    private List<TicketTierResponse> ticketTiers;
}
