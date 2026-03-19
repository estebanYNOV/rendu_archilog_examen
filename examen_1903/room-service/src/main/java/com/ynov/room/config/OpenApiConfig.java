package com.ynov.room.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI roomServiceAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Room Service API")
                        .description("Gestion des salles de coworking")
                        .version("1.0"));
    }
}