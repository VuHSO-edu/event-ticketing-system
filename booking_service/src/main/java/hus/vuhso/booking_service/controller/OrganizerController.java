package hus.vuhso.booking_service.controller;

import hus.vuhso.booking_service.dto.response.OrganizerAttendeeDTO;
import hus.vuhso.booking_service.dto.response.OrganizerBookingStatisticsDTO;
import hus.vuhso.booking_service.entity.Booking;
import hus.vuhso.booking_service.entity.role.BookingStatus;
import hus.vuhso.booking_service.repository.BookingRepository;
import hus.vuhso.booking_service.service.ExcelExportService;
import hus.vuhso.booking_service.util.ApiPaths;
import hus.vuhso.booking_service.util.BaseResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping(ApiPaths.ORGANIZER)
@RequiredArgsConstructor
@Slf4j
public class OrganizerController {

    private final BookingRepository bookingRepository;
    private final ExcelExportService excelExportService;
    private final RestTemplate restTemplate;

    @Value("${app.services.user}")
    private String userServiceUrl;

    @GetMapping("/statistics")
    public BaseResponse<OrganizerBookingStatisticsDTO> getStatistics(
            @RequestParam("eventIds") List<Long> eventIds) {

        List<Booking> bookings = bookingRepository.findByEventIdIn(eventIds);

        long totalBookings = bookings.size();
        long paidBookings = bookings.stream().filter(b -> b.getStatus() == BookingStatus.PAID).count();
        long pendingBookings = bookings.stream().filter(b -> b.getStatus() == BookingStatus.PENDING).count();
        long cancelledBookings = bookings.stream().filter(b -> b.getStatus() == BookingStatus.CANCELLED).count();
        long expiredBookings = bookings.stream().filter(b -> b.getStatus() == BookingStatus.EXPIRED).count();

        BigDecimal totalRevenue = bookingRepository.sumTotalAmountByEventIdsAndStatus(eventIds, BookingStatus.PAID);

        Map<String, Long> bookingsByEvent = bookings.stream()
                .collect(Collectors.groupingBy(b -> "Event #" + b.getEventId(), Collectors.counting()));

        Map<String, Long> bookingsByDay = bookings.stream()
                .filter(b -> b.getCreatedAt() != null)
                .collect(Collectors.groupingBy(
                        b -> b.getCreatedAt().toLocalDate().toString(),
                        TreeMap::new,
                        Collectors.counting()));

        List<Booking> paidOnly = bookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.PAID)
                .toList();

        Map<String, BigDecimal> revenueByEvent = paidOnly.stream()
                .collect(Collectors.groupingBy(
                        b -> "Event #" + b.getEventId(),
                        LinkedHashMap::new,
                        Collectors.reducing(BigDecimal.ZERO, Booking::getTotalAmount, BigDecimal::add)));

        OrganizerBookingStatisticsDTO stats = OrganizerBookingStatisticsDTO.builder()
                .totalBookings(totalBookings)
                .paidBookings(paidBookings)
                .pendingBookings(pendingBookings)
                .cancelledBookings(cancelledBookings)
                .expiredBookings(expiredBookings)
                .totalRevenue(totalRevenue)
                .bookingsByEvent(bookingsByEvent)
                .bookingsByDay(bookingsByDay)
                .revenueByEvent(revenueByEvent)
                .build();

        return BaseResponse.success(stats);
    }

    @GetMapping("/events/{eventId}/attendees")
    public BaseResponse<List<OrganizerAttendeeDTO>> getAttendees(
            @PathVariable Long eventId) {

        List<Booking> bookings = bookingRepository.findByEventId(eventId);
        Map<Long, Map<String, Object>> userMap = fetchUserBatch(
                bookings.stream().map(Booking::getUserId).distinct().collect(Collectors.toList()));

        List<OrganizerAttendeeDTO> attendees = bookings.stream()
                .map(b -> toAttendeeDTO(b, userMap))
                .collect(Collectors.toList());

        return BaseResponse.success(attendees);
    }

    @GetMapping("/events/{eventId}/attendees/export")
    public ResponseEntity<byte[]> exportAttendees(
            @PathVariable Long eventId,
            @RequestParam(value = "eventTitle", defaultValue = "") String eventTitle) {

        try {
            List<Booking> bookings = bookingRepository.findByEventId(eventId);
            Map<Long, Map<String, Object>> userMap = fetchUserBatch(
                    bookings.stream().map(Booking::getUserId).distinct().collect(Collectors.toList()));

            List<OrganizerAttendeeDTO> attendees = bookings.stream()
                    .map(b -> toAttendeeDTO(b, userMap))
                    .collect(Collectors.toList());

            byte[] excelBytes = excelExportService.exportAttendees(attendees, eventTitle);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDisposition(ContentDisposition.attachment()
                    .filename("attendees_event_" + eventId + ".xlsx")
                    .build());
            headers.setContentLength(excelBytes.length);

            return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Failed to export attendees for event {}: {}", eventId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @SuppressWarnings("unchecked")
    private Map<Long, Map<String, Object>> fetchUserBatch(List<Long> userIds) {
        if (userIds.isEmpty()) return Collections.emptyMap();
        try {
            String url = userServiceUrl + "/user/v1/internal/users/batch";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<List<Long>> requestEntity = new HttpEntity<>(userIds, headers);

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    requestEntity,
                    new ParameterizedTypeReference<Map<String, Object>>() {}
            );

            if (response.getBody() != null && Boolean.TRUE.equals(response.getBody().get("success"))) {
                Map<String, Object> data = (Map<String, Object>) response.getBody().get("data");
                Map<Long, Map<String, Object>> result = new HashMap<>();
                if (data != null) {
                    data.forEach((key, value) -> {
                        result.put(Long.valueOf(key), (Map<String, Object>) value);
                    });
                }
                return result;
            }
        } catch (Exception e) {
            log.warn("Failed to batch fetch user info: {}", e.getMessage());
        }
        return Collections.emptyMap();
    }

    private OrganizerAttendeeDTO toAttendeeDTO(Booking booking, Map<Long, Map<String, Object>> userMap) {
        Map<String, Object> userData = userMap.getOrDefault(booking.getUserId(), Collections.emptyMap());
        String userName = String.valueOf(userData.getOrDefault("username", ""));
        String email = String.valueOf(userData.getOrDefault("email", ""));

        String ticketInfo = booking.getItems() != null
                ? booking.getItems().stream()
                    .map(i -> "Tier#" + i.getTicketTierId() + " x" + i.getQuantity())
                    .collect(Collectors.joining(", "))
                : "";

        return OrganizerAttendeeDTO.builder()
                .bookingId(booking.getId())
                .userId(booking.getUserId())
                .userName(userName)
                .email(email)
                .status(booking.getStatus())
                .totalAmount(booking.getTotalAmount())
                .createdAt(booking.getCreatedAt())
                .ticketInfo(ticketInfo)
                .build();
    }
}
