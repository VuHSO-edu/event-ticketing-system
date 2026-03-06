package hus.vuhso.event_catalog_service.mapper;

import hus.vuhso.event_catalog_service.dto.response.EventDetailResponse;
import hus.vuhso.event_catalog_service.dto.response.EventResponse;
import hus.vuhso.event_catalog_service.dto.response.TicketTierResponse;
import hus.vuhso.event_catalog_service.entity.Event;
import hus.vuhso.event_catalog_service.entity.TicketTiers;

import java.util.List;

public class EventMapper {

    /** List view — no ticket tiers */
    public static EventResponse mapToResponse(Event event) {
        return EventResponse.builder()
                .id(event.getId())
                .title(event.getTitle())
                .description(event.getDescription())
                .location(event.getLocation())
                .enventDate(event.getEnventDate())
                .enventStatus(event.getEnventStatus())
                .build();
    }

    /** Detail view — includes ticket tiers */
    public static EventDetailResponse mapToDetailResponse(Event event, List<TicketTiers> tiers) {
        return EventDetailResponse.builder()
                .id(event.getId())
                .title(event.getTitle())
                .description(event.getDescription())
                .location(event.getLocation())
                .enventDate(event.getEnventDate())
                .enventStatus(event.getEnventStatus())
                .ticketTiers(tiers.stream().map(EventMapper::mapToTierResponse).toList())
                .build();
    }

    /** Single tier mapping */
    public static TicketTierResponse mapToTierResponse(TicketTiers tier) {
        return TicketTierResponse.builder()
                .id(tier.getId())
                .tierName(tier.getTierName())
                .price(tier.getPrice())
                .totalQuantity(tier.getTotalQuantity())
                .availableQuantity(tier.getAvailableQuantity())
                .build();
    }
}
