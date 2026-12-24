package com.guifelipetto.feedback.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class OpenApiConfig {

    @Bean
    public Clock systemClock() {
        return Clock.systemUTC();
    }

    @Bean
    public OpenAPI feedbackOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Portfolio Feedback API")
                        .version("2.0.0")
                        .description("Microserviço de feedbacks com moderação administrativa, rate limiting e classificação inteligente via Spring AI.")
                        .contact(new Contact()
                                .name("Guilherme Felipetto")
                                .email("guilhermezuchellifelipetto@gmail.com")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
