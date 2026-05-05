package hus.vuhso.event_catalog_service.service;

import hus.vuhso.event_catalog_service.dto.request.CreateEventRequest;
import hus.vuhso.event_catalog_service.dto.request.CreateTicketTierRequest;
import hus.vuhso.event_catalog_service.dto.request.EventFilterRequest;
import hus.vuhso.event_catalog_service.dto.response.EventDetailResponse;
import hus.vuhso.event_catalog_service.dto.response.EventResponse;
import hus.vuhso.event_catalog_service.dto.response.PagedResponse;
import hus.vuhso.event_catalog_service.dto.response.TicketTierResponse;

import java.util.List;

public interface EventService {

    /** GET /api/events — paginated list with optional filters */
    PagedResponse<EventResponse> getEvents(EventFilterRequest request);

    /** GET /api/events/search — search events by keyword */
    PagedResponse<EventResponse> searchEvents(EventFilterRequest request);

    /** GET /api/events/{id} — event detail with ticket tiers */
    EventDetailResponse getEventById(Long id);

    /** POST /api/events — create a new event */
    EventResponse createEvent(CreateEventRequest request);

    /** POST /api/events — create a new event with organizer */
    EventResponse createEvent(CreateEventRequest request, Long organizerId);

    /** POST /api/events/{id}/tiers — add ticket tiers to an event */
    List<TicketTierResponse> addTicketTiers(Long eventId, List<CreateTicketTierRequest> tiers);

    /** PUT /api/events/{eventId}/tiers/{tierId} — update a ticket tier */
    TicketTierResponse updateTicketTier(Long eventId, Long tierId, CreateTicketTierRequest request);

    /** DELETE /api/events/{eventId}/tiers/{tierId} — delete a ticket tier */
    void deleteTicketTier(Long eventId, Long tierId);

    /** PUT /api/events/{id} — update an existing event */
    EventResponse updateEvent(Long id, CreateEventRequest request);

    /** DELETE /api/events/{id} — delete an event */
    void deleteEvent(Long id);
}
