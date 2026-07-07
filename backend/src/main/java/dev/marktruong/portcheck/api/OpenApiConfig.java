package dev.marktruong.portcheck.api;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI portcheckOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("PortCheck API")
                        .description("Cargo entry screening: manifest filing, risk screening, "
                                + "officer review workflow, and reporting. See docs/api.md for an overview, "
                                + "or Project.md for the full domain model.")
                        .version("v1"));
    }
}
