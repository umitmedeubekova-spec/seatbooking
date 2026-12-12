package com.example.demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Separate contracts per version:
 * /v3/api-docs/v1 and /v3/api-docs/v2.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI hostelOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Hostel Booking API")
                        .description("Жатақхана орнын брондау порталы. v1 ескірген, v2 ағымдағы.")
                        .version("1.0.0"))
                .addServersItem(new Server()
                        .url("https://hostel.example")
                        .description("Production"));
    }

    @Bean
    GroupedOpenApi apiV1() {
        return GroupedOpenApi.builder()
                .group("v1")
                .pathsToMatch("/api/v1/**")
                .addOpenApiCustomizer(openApi -> openApi.info(openApi.getInfo().version("1.0.0")))
                .build();
    }

    @Bean
    GroupedOpenApi apiV2() {
        return GroupedOpenApi.builder()
                .group("v2")
                .pathsToMatch("/api/v2/**")
                .addOpenApiCustomizer(openApi -> openApi.info(openApi.getInfo().version("2.0.0")))
                .build();
    }
}
