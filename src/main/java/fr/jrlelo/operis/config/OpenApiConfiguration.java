package fr.jrlelo.operis.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.*;

@Configuration
public class OpenApiConfiguration {
  @Bean
  OpenAPI operisOpenApi() {
    return new OpenAPI()
        .info(
            new Info()
                .title("OPERIS REST API")
                .version("1.0.0")
                .description(
                    "Gestion collaborative de projets, tâches et abonnements. Connectez-vous via /api/auth/login puis Authorize."))
        .components(
            new Components()
                .addSecuritySchemes(
                    "bearerAuth",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
  }
}
