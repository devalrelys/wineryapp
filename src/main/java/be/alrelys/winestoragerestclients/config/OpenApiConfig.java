package be.alrelys.winestoragerestclients.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Schema;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class OpenApiConfig {

    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group("public")
                .pathsToMatch("/api/public/**")
                .build();
    }

    @Bean
    public GroupedOpenApi privateApi() {
        return GroupedOpenApi.builder()
                .group("private")
                .pathsToMatch("/api/private/**")
                .build();
    }

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Wine Storage API")
                        .version("1.0"))
                .components(new Components()
                        .addSchemas("ApiError", new Schema<>()
                                .type("object")
                                .addProperty("message", new Schema<>().type("string").example("Resource niet gevonden"))
                                .addProperty("path", new Schema<>().type("string").example("/api/wines/99"))
                                .addProperty("status", new Schema<>().type("integer").example(404))
                                .addProperty("errors", new Schema<>().type("object").example(Map.of("name", "mag niet leeg zijn")))
                        )
                );
    }
}
