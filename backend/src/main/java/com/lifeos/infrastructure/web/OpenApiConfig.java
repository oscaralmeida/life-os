package com.lifeos.infrastructure.web;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.SwaggerParseResult;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

/**
 * Carrega o contrato canônico em {@code contracts/openapi.yaml} (copiado via Maven resources).
 */
@Configuration
public class OpenApiConfig {

    private static final String OPENAPI_CLASSPATH = "contracts/openapi.yaml";

    @Bean
    OpenAPI lifeOsOpenApi() throws IOException {
        ClassPathResource resource = new ClassPathResource(OPENAPI_CLASSPATH);
        String yaml;
        try (InputStream in = resource.getInputStream()) {
            yaml = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        SwaggerParseResult result = new OpenAPIV3Parser().readContents(yaml, null, null);
        if (result.getOpenAPI() == null) {
            throw new IllegalStateException(
                    "Falha ao carregar OpenAPI: " + String.join("; ", result.getMessages()));
        }
        return result.getOpenAPI();
    }
}
