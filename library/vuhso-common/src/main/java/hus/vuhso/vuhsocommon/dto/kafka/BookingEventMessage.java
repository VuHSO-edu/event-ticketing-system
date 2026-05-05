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
public class BookingEventMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    private String idempotencyKey;
    private Long bookingId;
    private Long userId;
    private Long eventId;
    private String status;
    private Instant timestamp;
}
