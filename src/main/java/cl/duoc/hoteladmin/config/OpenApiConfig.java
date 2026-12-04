package cl.duoc.hoteladmin.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

/** Título y descripción de la página de Swagger. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiInfo() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Hotel Gran Santiago - Administración de usuarios")
                        .version("v1")
                        .description("API REST para gestionar los usuarios del panel de administración del hotel."));
    }
}
