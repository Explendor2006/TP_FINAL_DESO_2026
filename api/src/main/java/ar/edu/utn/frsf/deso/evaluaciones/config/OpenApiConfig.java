package ar.edu.utn.frsf.deso.evaluaciones.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de OpenAPI / Swagger UI para la documentación interactiva de la API.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI evaluacionesOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Gestión de Evaluaciones de Perfiles")
                        .description("Trabajo Práctico Final — Desarrollo de Software 2026 (UTN FRSF)")
                        .version("0.1.0"));
    }
}
