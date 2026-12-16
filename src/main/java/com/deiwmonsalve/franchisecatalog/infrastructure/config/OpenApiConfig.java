package com.deiwmonsalve.franchisecatalog.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Value("${app.openapi.server-url:http://localhost:8080}")
    private String serverUrl;

    @Bean
    public OpenAPI franchiseCatalogOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Franchise Catalog API")
                        .version("1.0.0")
                        .description("REST API built with Java 21, Spring Boot, and Hexagonal Architecture "
                                + "to manage franchises, branches, and product inventory.")
                        .contact(new Contact().name("Deiwin Monsalve").email("deiwin1987@gmail.com"))
                        .license(new License().name("MIT License").url("https://opensource.org/licenses/MIT")))
                .servers(List.of(new Server().url(serverUrl).description("Franchise Catalog API Server")));
    }
}
