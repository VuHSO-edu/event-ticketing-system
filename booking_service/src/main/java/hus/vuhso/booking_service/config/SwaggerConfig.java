package hus.vuhso.booking_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI bookingServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Booking Service API")
                        .description("REST API for creating and managing ticket bookings.\n\n" +
                                "**Security**: `userId` is extracted from the `X-User-Id` header injected by the API Gateway — never trust client-provided user identity.")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("vuhso")
                                .email("vuhso@hus.edu.vn")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8083")
                                .description("Local Development Server")));
    }
}
