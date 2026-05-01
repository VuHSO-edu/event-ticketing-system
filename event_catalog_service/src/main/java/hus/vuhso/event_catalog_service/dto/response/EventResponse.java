package hus.vuhso.event_catalog_service.dto.response;

import hus.vuhso.event_catalog_service.entity.role.EventStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class EventResponse {

    private Long id;
    private String title;
    private String description;
    private String location;
    private LocalDateTime eventDate;
    private EventStatus eventStatus;
    private Long fileId;
    private Double minPrice;
}
