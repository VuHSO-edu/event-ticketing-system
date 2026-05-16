package hus.vuhso.event_catalog_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableDiscoveryClient
@EnableScheduling
public class EventCatalogServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EventCatalogServiceApplication.class, args);
    }

}
