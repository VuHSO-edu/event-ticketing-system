package hus.vuhso.gateway_service.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.Collections;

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
                        .path("/user/v1/auth/**")
                        .uri(userServiceUrl))
                .route("user_service", r -> r
                        .path("/user/v1/users/**", "/user/v1/admin/**")
                        .uri(userServiceUrl))
                .route("user_files", r -> r
                        .path("/user/v1/files/**")
                        .uri(userServiceUrl))
                .route("event_service", r -> r
                        .path("/event/v1/events/**", "/event/v1/admin/**")
                        .uri(eventServiceUrl))
                .route("event_files", r -> r
                        .path("/event/v1/files/**")
                        .uri(eventServiceUrl))
                .route("booking_service", r -> r
                        .path("/booking/v1/bookings/**", "/booking/v1/payments/**", "/booking/v1/admin/**", "/booking/v1/organizer/**")
                        .uri(bookingServiceUrl))
                .build();
    }

    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration corsConfig = new CorsConfiguration();
        corsConfig.setAllowedOrigins(Arrays.asList("http://localhost:3000", "http://localhost:5173"));
        corsConfig.setMaxAge(3600L);
        corsConfig.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS", "HEAD"));
        corsConfig.setAllowedHeaders(Collections.singletonList("*"));
        corsConfig.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);

        return new CorsWebFilter(source);
    }
}
