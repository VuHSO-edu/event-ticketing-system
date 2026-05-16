package hus.vuhso.event_catalog_service.mapper;

import hus.vuhso.event_catalog_service.dto.response.EventDetailResponse;
import hus.vuhso.event_catalog_service.dto.response.EventResponse;
import hus.vuhso.event_catalog_service.dto.response.TicketTierResponse;
import hus.vuhso.event_catalog_service.entity.Event;
import hus.vuhso.event_catalog_service.entity.TicketTiers;

import java.util.List;

public class EventMapper {

    public static EventResponse mapToResponse(Event event) {
        return EventResponse.builder()
                .id(event.getId())
                .title(event.getTitle())
                .description(event.getDescription())
                .location(event.getLocation())
                .eventDate(event.getEventDate())
                .eventStatus(event.getEventStatus())
                .publishAt(event.getPublishAt())
                .publishStatus(event.getPublishStatus())
                .category(event.getCategory())
                .currency(event.getCurrency())
                .fileId(event.getFileId())
                .build();
    }

    public static EventResponse mapToResponse(Event event, List<TicketTiers> tiers) {
        Double minPrice = tiers.stream()
                .map(TicketTiers::getPrice)
                .min(Double::compareTo)
                .orElse(null);

        return EventResponse.builder()
                .id(event.getId())
                .title(event.getTitle())
                .description(event.getDescription())
                .location(event.getLocation())
                .eventDate(event.getEventDate())
                .eventStatus(event.getEventStatus())
                .publishAt(event.getPublishAt())
                .publishStatus(event.getPublishStatus())
                .category(event.getCategory())
                .currency(event.getCurrency())
                .fileId(event.getFileId())
                .minPrice(minPrice)
                .build();
    }

    public static EventDetailResponse mapToDetailResponse(Event event, List<TicketTiers> tiers) {
        return EventDetailResponse.builder()
                .id(event.getId())
                .title(event.getTitle())
                .description(event.getDescription())
                .location(event.getLocation())
                .eventDate(event.getEventDate())
                .eventStatus(event.getEventStatus())
                .publishAt(event.getPublishAt())
                .publishStatus(event.getPublishStatus())
                .category(event.getCategory())
                .currency(event.getCurrency())
                .fileId(event.getFileId())
                .ticketTiers(tiers.stream().map(EventMapper::mapToTierResponse).toList())
                .build();
    }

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
