package com.bahrdar_university.incident_reporting_system.business.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI incidentReportingOpenApi() {
        String schemeName = "basicAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("Bahir Dar Institute of Technology (BiT) Incident Reporting System API")
                        .version("v1")
                        .description("REST API exclusively for Bahir Dar Institute of Technology (BiT - Bahir Dar University) campus incident reporting, triage, assignment, and tracking."))
                .addSecurityItem(new SecurityRequirement().addList(schemeName))
                .components(new Components().addSecuritySchemes(schemeName,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic")));
    }

    /** Expose Spring Security's form login and logout endpoints in Swagger UI. */
    @Bean
    public OpenApiCustomizer authSecurityEndpointsCustomizer() {
        return openApi -> {
            Schema<?> loginSchema = new ObjectSchema()
                    .addProperty("email", new StringSchema().example("admin@bahrdar.edu.et"))
                    .addProperty("password", new StringSchema().format("password").example("Admin@12345"))
                    .required(List.of("email", "password"));

            Schema<?> loginOkSchema = new ObjectSchema()
                    .addProperty("authenticated", new io.swagger.v3.oas.models.media.BooleanSchema().example(true))
                    .addProperty("role", new StringSchema().example("ADMIN"));

            Operation loginOp = new Operation()
                    .tags(List.of("auth-controller"))
                    .summary("Sign in (session login)")
                    .description("Authenticates a user with email and password (form-urlencoded) and starts an HTTP session. Call GET /api/auth/csrf first if CSRF token cookie is not yet set.")
                    .security(List.of())
                    .requestBody(new RequestBody()
                            .required(true)
                            .content(new Content().addMediaType(
                                    org.springframework.http.MediaType.APPLICATION_FORM_URLENCODED_VALUE,
                                    new MediaType().schema(loginSchema))))
                    .responses(new ApiResponses()
                            .addApiResponse("200", new ApiResponse()
                                    .description("Login successful")
                                    .content(new Content().addMediaType(
                                            org.springframework.http.MediaType.APPLICATION_JSON_VALUE,
                                            new MediaType().schema(loginOkSchema))))
                            .addApiResponse("401", new ApiResponse().description("Invalid email or password"))
                            .addApiResponse("429", new ApiResponse().description("Too many failed login attempts")));

            Operation logoutOp = new Operation()
                    .tags(List.of("auth-controller"))
                    .summary("Sign out (invalidate session)")
                    .description("Logs out the current user and invalidates the HTTP session.")
                    .responses(new ApiResponses()
                            .addApiResponse("200", new ApiResponse().description("Signed out successfully")));

            openApi.path("/api/auth/login", new PathItem().post(loginOp));
            openApi.path("/api/auth/logout", new PathItem().post(logoutOp));
        };
    }
}
