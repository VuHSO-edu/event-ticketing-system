package hus.vuhso.booking_service.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingRequest {

    @JsonProperty("idempotencyKey")
    private String idempotencyKey;

    @NotNull(message = "Event ID is required")
    private Long eventId;

    @NotEmpty(message = "At least one ticket item is required")
    @Valid
    private List<BookingItemRequest> items;
}
