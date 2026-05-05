package hus.vuhso.vuhsocommon.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    private String idempotencyKey;
    private Long userId;
    private String userEmail;
    private Long eventId;
    private String eventTitle;
    private String reason;          // "RECOMMENDATION", "PROMOTION"
    private Instant timestamp;
}
