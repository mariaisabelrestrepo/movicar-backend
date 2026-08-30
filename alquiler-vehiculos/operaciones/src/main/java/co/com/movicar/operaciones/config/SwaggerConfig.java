package co.com.movicar.operaciones.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Microservicio Operaciones")
                        .description("Servicio encargado de orquestar las operaciones del sistema de alquiler"+
                                "Movicar, tiene una constante comunicación con el servicio vehiculos")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("MoviCar")
                                .email("Movicar2026@alquiler.com.co"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
