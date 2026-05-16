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
import hus.vuhso.event_catalog_service.entity.role.PublishStatus;
import hus.vuhso.event_catalog_service.mapper.EventMapper;
import hus.vuhso.event_catalog_service.repository.EventRepository;
import hus.vuhso.event_catalog_service.repository.TicketTiersRepository;
import hus.vuhso.event_catalog_service.service.EventService;
import hus.vuhso.event_catalog_service.util.EventSpecification;
import hus.vuhso.vuhsocommon.dto.kafka.NewEventMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final TicketTiersRepository ticketTiersRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    // ─── Scheduled Event Publishing ───────────────────────────────────────

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void publishScheduledEvents() {
        List<Event> scheduledEvents = eventRepository.findByPublishStatusAndPublishAtBefore(
                PublishStatus.SCHEDULED, LocalDateTime.now());

        for (Event event : scheduledEvents) {
            event.setPublishStatus(PublishStatus.PUBLISHED);
            event.setEventStatus(hus.vuhso.event_catalog_service.entity.role.EventStatus.PUBLISHED);
            eventRepository.save(event);
            log.info("Auto-published scheduled event: id={}, title={}", event.getId(), event.getTitle());
        }
    }

    // ─── GET /api/events ────────────────────────────────────────────────────

    @Override
    public PagedResponse<EventResponse> getEvents(EventFilterRequest request) {
        Specification<Event> spec = EventSpecification.buildSpecification(request);

        Pageable pageable = PageRequest.of(
                request.getPage(),
                request.getSize(),
                Sort.by(Sort.Direction.ASC, "eventDate"));

        Page<Event> page = eventRepository.findAll(spec, pageable);

        List<Long> eventIds = page.getContent().stream().map(Event::getId).toList();
        List<TicketTiers> allTiers = ticketTiersRepository.findByEventIdIn(eventIds);

        List<EventResponse> content = page.getContent()
                .stream()
                .map(event -> {
                    List<TicketTiers> eventTiers = allTiers.stream()
                            .filter(t -> t.getEventId().equals(event.getId()))
                            .toList();
                    return EventMapper.mapToResponse(event, eventTiers);
                })
                .toList();

        return PagedResponse.<EventResponse>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    // ─── GET /api/events/search ─────────────────────────────────────────────

    @Override
    public PagedResponse<EventResponse> searchEvents(EventFilterRequest request) {
        Specification<Event> spec = EventSpecification.buildSearchSpecification(request);

        Pageable pageable = PageRequest.of(
                request.getPage(),
                request.getSize(),
                Sort.by(Sort.Direction.DESC, "eventDate"));

        Page<Event> page = eventRepository.findAll(spec, pageable);

        List<Long> eventIds = page.getContent().stream().map(Event::getId).toList();
        List<TicketTiers> allTiers = ticketTiersRepository.findByEventIdIn(eventIds);

        List<EventResponse> content = page.getContent()
                .stream()
                .map(event -> {
                    List<TicketTiers> eventTiers = allTiers.stream()
                            .filter(t -> t.getEventId().equals(event.getId()))
                            .toList();
                    return EventMapper.mapToResponse(event, eventTiers);
                })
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
    public EventResponse createEvent(CreateEventRequest request) {
        return createEvent(request, null);
    }

    @Override
    @Transactional
    public EventResponse createEvent(CreateEventRequest request, Long organizerId) {
        validatePublishSchedule(request.getPublishStatus(), request.getPublishAt());

        String currency = request.getCurrency() != null ? request.getCurrency() : "USD";
        PublishStatus publishStatus = request.getPublishStatus() != null
                ? request.getPublishStatus() : PublishStatus.PUBLISHED;

        Event event = Event.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .location(request.getLocation())
                .eventDate(request.getEventDate())
                .eventStatus(request.getEventStatus())
                .publishAt(request.getPublishAt())
                .publishStatus(publishStatus)
                .category(request.getCategory())
                .currency(currency)
                .fileId(request.getFileId())
                .organizerId(organizerId)
                .build();

        Event saved = eventRepository.save(event);

        NewEventMessage kafkaMsg = NewEventMessage.builder()
                .eventId(saved.getId())
                .title(saved.getTitle())
                .description(saved.getDescription())
                .location(saved.getLocation())
                .eventDate(saved.getEventDate().toString())
                .timestamp(Instant.now())
                .build();
        kafkaTemplate.send("new-events", saved.getId().toString(), kafkaMsg);
        log.info("Sent new-event to Kafka: eventId={}, title={}", saved.getId(), saved.getTitle());

        return EventMapper.mapToResponse(saved);
    }

    // ─── POST /api/events/{id}/tiers ─────────────────────────────────────────

    @Override
    @Transactional
    public List<TicketTierResponse> addTicketTiers(Long eventId, List<CreateTicketTierRequest> tiers) {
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
                        .availableQuantity(t.getTotalQuantity())
                        .build())
                .toList();

        List<TicketTiers> saved = ticketTiersRepository.saveAll(entities);
        return saved.stream().map(EventMapper::mapToTierResponse).toList();
    }

    @Override
    @Transactional
    public TicketTierResponse updateTicketTier(Long eventId, Long tierId, CreateTicketTierRequest request) {
        TicketTiers tier = ticketTiersRepository.findById(tierId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Ticket tier not found with id: " + tierId));

        if (!tier.getEventId().equals(eventId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Ticket tier does not belong to event: " + eventId);
        }

        tier.setTierName(request.getTierName());
        tier.setPrice(request.getPrice());
        int diff = request.getTotalQuantity() - tier.getTotalQuantity();
        tier.setTotalQuantity(request.getTotalQuantity());
        tier.setAvailableQuantity(tier.getAvailableQuantity() + diff);

        TicketTiers saved = ticketTiersRepository.save(tier);
        return EventMapper.mapToTierResponse(saved);
    }

    @Override
    @Transactional
    public void deleteTicketTier(Long eventId, Long tierId) {
        TicketTiers tier = ticketTiersRepository.findById(tierId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Ticket tier not found with id: " + tierId));

        if (!tier.getEventId().equals(eventId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Ticket tier does not belong to event: " + eventId);
        }

        ticketTiersRepository.delete(tier);
    }

    // ─── PUT /api/events/{id} ────────────────────────────────────────────────

    @Override
    @Transactional
    public EventResponse updateEvent(Long id, CreateEventRequest request) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found with id: " + id));

        validatePublishStatusTransition(event.getPublishStatus(), request.getPublishStatus());
        validatePublishSchedule(request.getPublishStatus(), request.getPublishAt());

        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setLocation(request.getLocation());
        event.setEventDate(request.getEventDate());
        event.setEventStatus(request.getEventStatus());
        event.setPublishAt(request.getPublishAt());
        if (request.getPublishStatus() != null) {
            event.setPublishStatus(request.getPublishStatus());
        }
        event.setCategory(request.getCategory());
        event.setCurrency(request.getCurrency() != null ? request.getCurrency() : event.getCurrency());
        event.setFileId(request.getFileId());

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

    // ─── Validation ─────────────────────────────────────────────────────────

    private void validatePublishSchedule(PublishStatus publishStatus, LocalDateTime publishAt) {
        if (publishStatus == PublishStatus.SCHEDULED) {
            if (publishAt == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "publishAt is required when publishStatus is SCHEDULED");
            }
            if (publishAt.isBefore(LocalDateTime.now())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "publishAt must be a future time");
            }
        }
    }

    private void validatePublishStatusTransition(PublishStatus current, PublishStatus next) {
        if (current == PublishStatus.PUBLISHED && (next == PublishStatus.DRAFT || next == PublishStatus.SCHEDULED)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "PUBLISHED event cannot revert to DRAFT or SCHEDULED");
        }
    }
}
