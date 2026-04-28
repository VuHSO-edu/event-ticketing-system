package hus.vuhso.event_catalog_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI eventCatalogOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Event Catalog Service API")
                        .description("REST API for managing and browsing events.\n\n" +
                                "Supports **pagination** and **filtering** by location and date range.")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("vuhso")
                                .email("vuhso@hus.edu.vn"))
                        .license(new License()
                                .name("MIT License")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8082")
                                .description("Local Development Server")));
    }
}
