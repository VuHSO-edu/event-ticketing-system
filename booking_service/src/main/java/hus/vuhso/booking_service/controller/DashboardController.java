package hus.vuhso.booking_service.controller;

import hus.vuhso.booking_service.entity.Booking;
import hus.vuhso.booking_service.entity.role.BookingStatus;
import hus.vuhso.booking_service.repository.BookingRepository;
import hus.vuhso.booking_service.util.BaseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/booking/v1/admin/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final BookingRepository bookingRepository;

    @GetMapping("/overview")
    public BaseResponse<Map<String, Object>> getOverview() {
        List<Booking> allBookings = bookingRepository.findAll();

        long totalBookings = allBookings.size();
        long paidBookings = allBookings.stream().filter(b -> b.getStatus() == BookingStatus.PAID).count();
        long pendingBookings = allBookings.stream().filter(b -> b.getStatus() == BookingStatus.PENDING).count();
        long cancelledBookings = allBookings.stream().filter(b -> b.getStatus() == BookingStatus.CANCELLED).count();
        long expiredBookings = allBookings.stream().filter(b -> b.getStatus() == BookingStatus.EXPIRED).count();

        BigDecimal totalRevenue = bookingRepository.sumTotalAmountByStatus(BookingStatus.PAID);

        Map<String, Long> bookingsByEvent = allBookings.stream()
                .collect(Collectors.groupingBy(b -> "Event #" + b.getEventId(), Collectors.counting()));

        Map<String, Long> bookingsByDay = allBookings.stream()
                .filter(b -> b.getCreatedAt() != null)
                .collect(Collectors.groupingBy(
                        b -> b.getCreatedAt().toLocalDate().toString(),
                        TreeMap::new,
                        Collectors.counting()));

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalBookings", totalBookings);
        stats.put("paidBookings", paidBookings);
        stats.put("pendingBookings", pendingBookings);
        stats.put("cancelledBookings", cancelledBookings);
        stats.put("expiredBookings", expiredBookings);
        stats.put("totalRevenue", totalRevenue);
        stats.put("bookingsByDay", bookingsByDay);
        stats.put("topBookedEvents", bookingsByEvent.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new)));

        return BaseResponse.success(stats);
    }

    @GetMapping("/revenue")
    public BaseResponse<Map<String, Object>> getRevenueStats() {
        List<Booking> paidBookings = bookingRepository.findAll().stream()
                .filter(b -> b.getStatus() == BookingStatus.PAID)
                .toList();

        BigDecimal totalRevenue = paidBookings.stream()
                .map(Booking::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, BigDecimal> revenueByDay = paidBookings.stream()
                .filter(b -> b.getCreatedAt() != null)
                .collect(Collectors.groupingBy(
                        b -> b.getCreatedAt().toLocalDate().toString(),
                        TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, Booking::getTotalAmount, BigDecimal::add)));

        Map<Long, BigDecimal> revenueByEvent = paidBookings.stream()
                .collect(Collectors.groupingBy(
                        Booking::getEventId,
                        Collectors.reducing(BigDecimal.ZERO, Booking::getTotalAmount, BigDecimal::add)));

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalRevenue", totalRevenue);
        stats.put("revenueByDay", revenueByDay);
        stats.put("revenueByEvent", revenueByEvent.entrySet().stream()
                .sorted(Map.Entry.<Long, BigDecimal>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toMap(
                        e -> "Event #" + e.getKey(),
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new)));

        return BaseResponse.success(stats);
    }
}
