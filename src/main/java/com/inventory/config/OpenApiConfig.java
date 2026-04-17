package com.inventory.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI inventoryOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Inventory Management API")
                        .description("REST API for product catalog, stock alerts, supplier mapping, and transaction history.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Utkarsh")
                                .email("utkarsh@example.com")));
    }
}
