package hus.vuhso.event_catalog_service.dto.request;

import hus.vuhso.event_catalog_service.entity.role.EventStatus;
import hus.vuhso.event_catalog_service.entity.role.PublishStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateEventRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotBlank(message = "Location is required")
    private String location;

    @NotNull(message = "Event date is required")
    private LocalDateTime eventDate;

    @NotNull(message = "Event status is required")
    private EventStatus eventStatus;

    private LocalDateTime publishAt;

    private PublishStatus publishStatus;

    private String category;

    private String currency;

    private Long fileId;
}
