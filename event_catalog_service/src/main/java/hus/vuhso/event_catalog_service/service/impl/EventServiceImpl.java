package hus.vuhso.event_catalog_service.service.impl;

import hus.vuhso.event_catalog_service.dto.request.CreateEventRequest;
import hus.vuhso.event_catalog_service.dto.request.CreateTicketTierRequest;
import hus.vuhso.event_catalog_service.dto.request.EventFilterRequest;
import hus.vuhso.event_catalog_service.dto.response.EventDetailResponse;
import hus.vuhso.event_catalog_service.dto.response.EventResponse;
import hus.vuhso.event_catalog_service.dto.response.PagedResponse;
import hus.vuhso.event_catalog_service.dto.response.TicketTierResponse;
import hus.vuhso.event_catalog_service.entity.Event;
import hus.vuhso.event_catalog_service.entity.TicketTiers;
import hus.vuhso.event_catalog_service.mapper.EventMapper;
import hus.vuhso.event_catalog_service.repository.EventRepository;
import hus.vuhso.event_catalog_service.repository.TicketTiersRepository;
import hus.vuhso.event_catalog_service.service.EventService;
import hus.vuhso.event_catalog_service.util.EventSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final TicketTiersRepository ticketTiersRepository;

    // ─── GET /api/events ────────────────────────────────────────────────────

    @Override
    public PagedResponse<EventResponse> getEvents(EventFilterRequest request) {
        Specification<Event> spec = EventSpecification.buildSpecification(request);

        Pageable pageable = PageRequest.of(
                request.getPage(),
                request.getSize(),
                Sort.by(Sort.Direction.ASC, "eventDate"));

        Page<Event> page = eventRepository.findAll(spec, pageable);

        List<EventResponse> content = page.getContent()
                .stream()
                .map(EventMapper::mapToResponse)
                .toList();

        return PagedResponse.<EventResponse>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    // ─── GET /api/events/{id} ────────────────────────────────────────────────

    @Override
    public EventDetailResponse getEventById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found with id: " + id));

        List<TicketTiers> tiers = ticketTiersRepository.findByEventId(id);
        return EventMapper.mapToDetailResponse(event, tiers);
    }

    // ─── POST /api/events ────────────────────────────────────────────────────

    @Override
    @Transactional
    public EventResponse createEvent(CreateEventRequest request) {
        Event event = Event.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .location(request.getLocation())
                .eventDate(request.getEventDate())
                .eventStatus(request.getEventStatus())
                .build();

        Event saved = eventRepository.save(event);
        return EventMapper.mapToResponse(saved);
    }

    // ─── POST /api/events/{id}/tiers ─────────────────────────────────────────

    @Override
    @Transactional
    public List<TicketTierResponse> addTicketTiers(Long eventId, List<CreateTicketTierRequest> tiers) {
        // Validate event exists
        if (!eventRepository.existsById(eventId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Event not found with id: " + eventId);
        }

        List<TicketTiers> entities = tiers.stream()
                .map(t -> TicketTiers.builder()
                        .eventId(eventId)
                        .tierName(t.getTierName())
                        .price(t.getPrice())
                        .totalQuantity(t.getTotalQuantity())
                        .availableQuantity(t.getTotalQuantity()) // initially all available
                        .build())
                .toList();

        List<TicketTiers> saved = ticketTiersRepository.saveAll(entities);
        return saved.stream().map(EventMapper::mapToTierResponse).toList();
    }

    // ─── PUT /api/events/{id} ────────────────────────────────────────────────

    @Override
    @Transactional
    public EventResponse updateEvent(Long id, CreateEventRequest request) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found with id: " + id));

        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setLocation(request.getLocation());
        event.setEventDate(request.getEventDate());
        event.setEventStatus(request.getEventStatus());

        Event saved = eventRepository.save(event);
        return EventMapper.mapToResponse(saved);
    }

    // ─── DELETE /api/events/{id} ────────────────────────────────────────────────

    @Override
    @Transactional
    public void deleteEvent(Long id) {
        if (!eventRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Event not found with id: " + id);
        }
        eventRepository.deleteById(id);
    }
}
