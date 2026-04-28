package hus.vuhso.gateway_service.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class RouteConfig {

    @Value("${app.services.user}")
    private String userServiceUrl;

    @Value("${app.services.event}")
    private String eventServiceUrl;

    @Value("${app.services.booking}")
    private String bookingServiceUrl;

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("user_auth", r -> r
                        .path("/api/v1/auth/**")
                        .uri(userServiceUrl))
                .route("user_service", r -> r
                        .path("/api/v1/users/**", "/api/v1/admin/**")
                        .filters(f -> f.rewritePath("/api/v1/(?<remaining>.*)", "/api/${remaining}"))
                        .uri(userServiceUrl))
                .route("event_files", r -> r
                        .path("/api/v1/files/**")
                        .filters(f -> f.rewritePath("/api/v1/(?<remaining>.*)", "/api/v1/${remaining}"))
                        .uri(eventServiceUrl))
                .route("event_service", r -> r
                        .path("/api/v1/events/**")
                        .filters(f -> f.rewritePath("/api/v1/(?<remaining>.*)", "/api/${remaining}"))
                        .uri(eventServiceUrl))
                .route("booking_service", r -> r
                        .path("/api/v1/bookings/**", "/api/v1/payments/**")
                        .filters(f -> f.rewritePath("/api/v1/(?<remaining>.*)", "/api/${remaining}"))
                        .uri(bookingServiceUrl))
                .build();
    }
}