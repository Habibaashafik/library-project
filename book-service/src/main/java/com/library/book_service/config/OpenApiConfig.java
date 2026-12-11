package com.library.book_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI booksOpenApi() {
        return new OpenAPI().info(new Info().title("Library Book Service API")
                .version("1.0.0")
                .description("Book catalog, categories and physical copies. "
                        + "Identity comes from the X-User-Id / X-User-Role headers set by the API Gateway."));
    }
}
