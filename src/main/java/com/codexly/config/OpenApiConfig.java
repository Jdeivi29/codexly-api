package com.codexly.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@OpenAPIDefinition(
        info = @Info(
                title = "Codexly ERP API",
                version = "1.0.0",
                description = "REST API for Codexly mini ERP — covers IAM, catalog, sales, billing, inventory, logistics, CRM, accounting, procurement, treasury, commission, returns, payment, notification, reporting, and system modules.",
                contact = @Contact(name = "Codexly", email = "support@codexly.com")
        ),
        servers = {
                @Server(url = "/codexly/api/v1", description = "Default server")
        }
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER,
        description = "JWT token obtained from POST /iam/sign-in. Use 'Bearer <token>' format."
)
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenApiCustomizer globalResponses() {
        return openApi -> openApi.getPaths().values().forEach(pathItem ->
                pathItem.readOperations().forEach(operation -> {
                    operation.getResponses().addApiResponse("400", errorResponse("Bad Request — validation failed"));
                    operation.getResponses().addApiResponse("401", errorResponse("Unauthorized — missing or invalid JWT"));
                    operation.getResponses().addApiResponse("403", errorResponse("Forbidden — insufficient permissions"));
                    operation.getResponses().addApiResponse("404", errorResponse("Not Found — resource does not exist"));
                    operation.getResponses().addApiResponse("429", errorResponse("Too Many Requests — rate limit exceeded"));
                    operation.getResponses().addApiResponse("500", errorResponse("Internal Server Error"));
                })
        );
    }

    private ApiResponse errorResponse(String description) {
        Schema<?> schema = new Schema<>()
                .addProperty("code", new Schema<>().type("integer").example(400))
                .addProperty("message", new Schema<>().type("string").example(description))
                .addProperty("data", new Schema<>().nullable(true));
        return new ApiResponse()
                .description(description)
                .content(new Content().addMediaType("application/json",
                        new MediaType().schema(schema)));
    }

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI();
    }
}
