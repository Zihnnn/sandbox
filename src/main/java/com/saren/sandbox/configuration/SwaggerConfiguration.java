package com.saren.sandbox.configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

@Configuration
@RequiredArgsConstructor
public class SwaggerConfiguration {

  @Bean
  public OpenAPI springOpenApiConfig() {
    return new OpenAPI()
            .components(new Components()
                    .addSecuritySchemes("api-key", new SecurityScheme()
                            .type(SecurityScheme.Type.APIKEY)
                            .description("Api Key access")
                            .in(SecurityScheme.In.HEADER)
                            .name("X-API-Key")))
            .info(new Info().title("Sandbox API")
                    .description("Sandbox API for experimenting")
                    .version("1.0.0")
                    .contact(new Contact().name("API Support")
                            .email("zihnnn@gmail.com")));
  }
}