package hus.vuhso.event_catalog_service.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TicketTierResponse {

    private Long id;
    private String tierName;
    private Double price;
    private Integer totalQuantity;
    private Integer availableQuantity;
}
