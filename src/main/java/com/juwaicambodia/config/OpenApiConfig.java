package com.juwaicambodia.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI () {

        return new OpenAPI().info(
            new Info().title("Juwai Cambodia Property Platform API")
                    .description("Backend REST API for the Juwai Cambodia nationwide " + 
                        "real estate platform. All endpoints require JWT authentication " +
                        "except those marked as public."
                    )
                    .version("1.0.0")
                    .contact(new Contact()
                        .name("Juwai Cambodia Engineering")
                        //.email("")
                    ) 
            )
            .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
            .components(new Components()
                .addSecuritySchemes("bearerAuth", new SecurityScheme()
                    .name("bearerAuth")
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .description("Paste your JWT token here (without 'Bearer ' prefix)")
                )
            );

    }
    
}
