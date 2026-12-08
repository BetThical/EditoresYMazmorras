package usc.etse.editoresymazmorras.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                //Información de nuestra API.
                .info(new Info()
                        .title("API de Editores y Mazmorras")
                        .version("1.0.0")
                        .description("API REST de la aplicación Editores y Mazmorras. Gestiona usuarios, mazmorras, lógica de juego y autenticación."));
    }
}