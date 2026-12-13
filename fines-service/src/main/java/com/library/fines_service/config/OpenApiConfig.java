package com.library.fines_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI finesOpenApi() {
        return new OpenAPI().info(new Info().title("Library Fines Service API")
                .version("1.0.0").description("Calculates and manages fines for returned overdue loans."));
    }
}
