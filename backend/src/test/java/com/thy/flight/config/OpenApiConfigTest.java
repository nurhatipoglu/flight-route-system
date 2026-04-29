package com.thy.flight.config;

import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiConfigTest {

    private final OpenApiConfig openApiConfig = new OpenApiConfig();

    @Test
    void customOpenAPI_hasCorrectTitle() {
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        assertThat(openAPI.getInfo()).isNotNull();
        assertThat(openAPI.getInfo().getTitle()).isEqualTo("Flight Route API");
    }

    @Test
    void customOpenAPI_hasVersion() {
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        assertThat(openAPI.getInfo().getVersion()).isEqualTo("1.0");
    }

    @Test
    void customOpenAPI_hasDescription() {
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        assertThat(openAPI.getInfo().getDescription()).isNotBlank();
    }

    @Test
    void customOpenAPI_hasBearerSecurityScheme() {
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        assertThat(openAPI.getComponents()).isNotNull();
        assertThat(openAPI.getComponents().getSecuritySchemes()).containsKey("Bearer");
        assertThat(openAPI.getComponents().getSecuritySchemes().get("Bearer").getScheme())
                .isEqualTo("bearer");
        assertThat(openAPI.getComponents().getSecuritySchemes().get("Bearer").getBearerFormat())
                .isEqualTo("JWT");
    }

    @Test
    void customOpenAPI_hasSecurityRequirement() {
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        assertThat(openAPI.getSecurity()).isNotEmpty();
        assertThat(openAPI.getSecurity().get(0).get("Bearer")).isNotNull();
    }
}
