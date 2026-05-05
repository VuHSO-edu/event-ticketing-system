package hus.vuhso.event_catalog_service.controller;

import hus.vuhso.event_catalog_service.dto.request.CreateEventRequest;
import hus.vuhso.event_catalog_service.dto.request.CreateTicketTierRequest;
import hus.vuhso.event_catalog_service.dto.request.EventFilterRequest;
import hus.vuhso.event_catalog_service.dto.response.EventDetailResponse;
import hus.vuhso.event_catalog_service.dto.response.EventResponse;
import hus.vuhso.event_catalog_service.dto.response.PagedResponse;
import hus.vuhso.event_catalog_service.dto.response.TicketTierResponse;
import hus.vuhso.event_catalog_service.service.EventService;
import hus.vuhso.event_catalog_service.util.ApiPaths;
import hus.vuhso.event_catalog_service.util.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Tag(name = "Events", description = "API for browsing and managing events")
@RestController
@RequestMapping(ApiPaths.EVENTS)
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;


    @Operation(summary = "Get list of events", description = "Returns a paginated list of events. Supports optional filtering by location (partial match) and date range.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully retrieved event list", content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    })
    @GetMapping
    public BaseResponse<PagedResponse<EventResponse>> getEvents(
            @Parameter(description = "Filter by location (case-insensitive, partial match). Example: Hanoi") @RequestParam(required = false) String location,

            @Parameter(description = "Filter from date-time (ISO 8601). Example: 2025-01-01T00:00:00") @RequestParam(required = false) String dateFrom,

            @Parameter(description = "Filter up to date-time (ISO 8601). Example: 2026-12-31T23:59:59") @RequestParam(required = false) String dateTo,

            @Parameter(description = "Page number (0-indexed, default: 0)") @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Items per page (default: 10)") @RequestParam(defaultValue = "10") int size,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Role", required = false) String role) {

        EventFilterRequest request = new EventFilterRequest();
        request.setLocation(location);
        request.setPage(page);
        request.setSize(size);
        if (dateFrom != null)
            request.setDateFrom(LocalDateTime.parse(dateFrom));
        if (dateTo != null)
            request.setDateTo(LocalDateTime.parse(dateTo));

        if ("ORGANIZER".equalsIgnoreCase(role) && userId != null) {
            request.setOrganizerId(userId);
        }

        return BaseResponse.success(eventService.getEvents(request));
    }

    @Operation(summary = "Search events", description = "Full-text search across event title and description, with optional filters.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully retrieved event list", content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    })
    @GetMapping("/search")
    public BaseResponse<PagedResponse<EventResponse>> searchEvents(
            @Parameter(description = "Search query (matches title and description)", required = true) @RequestParam String q,

            @Parameter(description = "Filter by event status (DRAFT, PUBLISHED, CANCELLED, COMPLETED)") @RequestParam(required = false) String status,

            @Parameter(description = "Filter by location (case-insensitive, partial match)") @RequestParam(required = false) String location,

            @Parameter(description = "Filter from date-time (ISO 8601)") @RequestParam(required = false) String dateFrom,

            @Parameter(description = "Filter up to date-time (ISO 8601)") @RequestParam(required = false) String dateTo,

            @Parameter(description = "Page number (0-indexed, default: 0)") @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Items per page (default: 10)") @RequestParam(defaultValue = "10") int size,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Role", required = false) String role) {

        EventFilterRequest request = new EventFilterRequest();
        request.setSearch(q);
        request.setStatus(status);
        request.setLocation(location);
        request.setPage(page);
        request.setSize(size);
        if (dateFrom != null)
            request.setDateFrom(LocalDateTime.parse(dateFrom));
        if (dateTo != null)
            request.setDateTo(LocalDateTime.parse(dateTo));

        if ("ORGANIZER".equalsIgnoreCase(role) && userId != null) {
            request.setOrganizerId(userId);
        }

        return BaseResponse.success(eventService.searchEvents(request));
    }

    @Operation(summary = "Get event detail", description = "Returns full details of a single event, including all associated ticket tiers.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event found", content = @Content(schema = @Schema(implementation = BaseResponse.class))),
            @ApiResponse(responseCode = "404", description = "Event not found", content = @Content)
    })
    @GetMapping("/{id}")
    public BaseResponse<EventDetailResponse> getEventById(
            @Parameter(description = "Event ID", required = true, example = "1") @PathVariable Long id) {
        return BaseResponse.success(eventService.getEventById(id));
    }

    @Operation(summary = "Create a new event", description = "Creates a new event. Requires Admin or Organizer role (enforced by API Gateway).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Event created successfully", content = @Content(schema = @Schema(implementation = BaseResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request body", content = @Content)
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BaseResponse<EventResponse> createEvent(
            @Valid @RequestBody CreateEventRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        return BaseResponse.success("Event created successfully",
                eventService.createEvent(request, userId));
    }

    @Operation(summary = "Add ticket tiers to an event", description = "Adds one or more ticket tiers to an existing event. Requires Admin role (enforced by API Gateway).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Ticket tiers added successfully", content = @Content(schema = @Schema(implementation = BaseResponse.class))),
            @ApiResponse(responseCode = "404", description = "Event not found", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request body", content = @Content)
    })
    @PostMapping("/{id}/tiers")
    @ResponseStatus(HttpStatus.CREATED)
    public BaseResponse<List<TicketTierResponse>> addTicketTiers(
            @Parameter(description = "Event ID", required = true, example = "1") @PathVariable Long id,
            @Valid @RequestBody List<@Valid CreateTicketTierRequest> tiers) {
        return BaseResponse.success("Ticket tiers added successfully", eventService.addTicketTiers(id, tiers));
    }

    @Operation(summary = "Update a ticket tier", description = "Updates an existing ticket tier.")
    @PutMapping("/{eventId}/tiers/{tierId}")
    public BaseResponse<TicketTierResponse> updateTicketTier(
            @PathVariable Long eventId,
            @PathVariable Long tierId,
            @Valid @RequestBody CreateTicketTierRequest request) {
        return BaseResponse.success("Ticket tier updated successfully", eventService.updateTicketTier(eventId, tierId, request));
    }

    @Operation(summary = "Delete a ticket tier", description = "Deletes a ticket tier from an event.")
    @DeleteMapping("/{eventId}/tiers/{tierId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTicketTier(
            @PathVariable Long eventId,
            @PathVariable Long tierId) {
        eventService.deleteTicketTier(eventId, tierId);
    }

    @Operation(summary = "Update an event", description = "Updates an existing event. Requires Admin or Organizer role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event updated successfully", content = @Content(schema = @Schema(implementation = BaseResponse.class))),
            @ApiResponse(responseCode = "404", description = "Event not found", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request body", content = @Content)
    })
    @PutMapping("/{id}")
    public BaseResponse<EventResponse> updateEvent(
            @Parameter(description = "Event ID", required = true) @PathVariable Long id,
            @Valid @RequestBody CreateEventRequest request) {
        return BaseResponse.success("Event updated successfully", eventService.updateEvent(id, request));
    }

    @Operation(summary = "Delete an event", description = "Deletes an event. Requires Admin role.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Event deleted successfully", content = @Content),
            @ApiResponse(responseCode = "404", description = "Event not found", content = @Content)
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEvent(
            @Parameter(description = "Event ID", required = true) @PathVariable Long id) {
        eventService.deleteEvent(id);
    }
}
