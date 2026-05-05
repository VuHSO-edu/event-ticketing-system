package hus.vuhso.booking_service.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@Slf4j
public class KafkaConfig {

    @Value("${app.kafka.topics.booking-request}")
    private String bookingRequestTopic;

    @Value("${app.kafka.topics.booking-dlq}")
    private String bookingDlqTopic;

    @Value("${app.kafka.topics.booking-event:booking-events}")
    private String bookingEventTopic;

    @Bean
    public NewTopic bookingRequestTopic() {
        return TopicBuilder.name(bookingRequestTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic bookingDlqTopic() {
        return TopicBuilder.name(bookingDlqTopic)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic bookingEventTopic() {
        return TopicBuilder.name(bookingEventTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
