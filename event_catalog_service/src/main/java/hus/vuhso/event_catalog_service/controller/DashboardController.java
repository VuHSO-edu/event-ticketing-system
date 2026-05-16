package hus.vuhso.event_catalog_service.controller;

import hus.vuhso.event_catalog_service.entity.Event;
import hus.vuhso.event_catalog_service.entity.role.EventStatus;
import hus.vuhso.event_catalog_service.entity.role.PublishStatus;
import hus.vuhso.event_catalog_service.repository.EventRepository;
import hus.vuhso.event_catalog_service.util.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "Admin Dashboard", description = "Admin dashboard analytics for events")
@RestController
@RequestMapping("/event/v1/admin/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final EventRepository eventRepository;

    @Operation(summary = "Get overview statistics")
    @GetMapping("/overview")
    public BaseResponse<Map<String, Object>> getOverview() {
        List<Event> allEvents = eventRepository.findAll();

        long totalEvents = allEvents.size();
        long publishedEvents = allEvents.stream().filter(e -> e.getEventStatus() == EventStatus.PUBLISHED).count();
        long scheduledEvents = allEvents.stream().filter(e -> e.getPublishStatus() == PublishStatus.SCHEDULED).count();
        long draftEvents = allEvents.stream().filter(e -> e.getEventStatus() == EventStatus.DRAFT).count();
        long cancelledEvents = allEvents.stream().filter(e -> e.getEventStatus() == EventStatus.CANCELLED).count();

        Map<String, Long> eventsByCategory = allEvents.stream()
                .filter(e -> e.getCategory() != null)
                .collect(Collectors.groupingBy(Event::getCategory, Collectors.counting()));

        Map<String, Long> eventsByCurrency = allEvents.stream()
                .filter(e -> e.getCurrency() != null)
                .collect(Collectors.groupingBy(Event::getCurrency, Collectors.counting()));

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEvents", totalEvents);
        stats.put("publishedEvents", publishedEvents);
        stats.put("scheduledEvents", scheduledEvents);
        stats.put("draftEvents", draftEvents);
        stats.put("cancelledEvents", cancelledEvents);
        stats.put("eventsByCategory", eventsByCategory);
        stats.put("eventsByCurrency", eventsByCurrency);

        return BaseResponse.success(stats);
    }
}
