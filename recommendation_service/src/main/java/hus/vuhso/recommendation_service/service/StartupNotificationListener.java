package hus.vuhso.recommendation_service.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
@Slf4j
public class StartupNotificationListener {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${app.notification.admin-email:nv.vuhso@gmail.com}")
    private String adminEmail;

    @Value("${app.notification.service-url:http://localhost:8085}")
    private String notificationServiceUrl;

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> body = Map.of(
                    "to", adminEmail,
                    "subject", "[EventTix] Recommendation Service Started",
                    "text", """
                            Recommendation Service da khoi chay thanh cong!

                            Service: recommendation_service
                            Port: 8084
                            Status: RUNNING

                            — EventTix System Monitoring
                            """
            );

            HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);
            restTemplate.postForEntity(
                    notificationServiceUrl + "/api/notification/send-email",
                    request,
                    String.class
            );

            log.info("Startup notification sent to {}", adminEmail);
        } catch (Exception e) {
            log.warn("Failed to send startup notification: {}", e.getMessage());
        }
    }
}
