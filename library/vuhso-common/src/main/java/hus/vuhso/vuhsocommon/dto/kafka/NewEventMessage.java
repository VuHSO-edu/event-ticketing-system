package hus.vuhso.vuhsocommon.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewEventMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long eventId;
    private String title;
    private String description;
    private String location;
    private String eventDate;
    private String category;
    private Instant timestamp;
}
