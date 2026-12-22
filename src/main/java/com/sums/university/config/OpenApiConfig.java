package com.sums.university.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI universityOpenApi(org.springframework.context.ApplicationContext context) {
        // Include view-returning MVC controllers as well as @RestController endpoints.
        for (String name : context.getBeanNamesForAnnotation(org.springframework.stereotype.Controller.class)) {
            Class<?> type = context.getType(name);
            if (type != null && type.getPackageName().equals("com.sums.university.controller")) {
                org.springdoc.core.utils.SpringDocUtils.getConfig().addRestControllers(type);
            }
        }
        return new OpenAPI().info(new Info().title("AGU Smart University HTTP Endpoints")
                .version("0.0.1")
                .description("All existing HTTP endpoints, including HTML pages, form actions, JSON and downloads. "
                        + "Sign in through /login using a session cookie. Mutations require a CSRF token. "
                        + "Role and record ownership checks still apply. See docs/api/README.md."))
                .components(new Components().addSecuritySchemes("sessionCookie", new SecurityScheme()
                        .type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.COOKIE).name("SUMS_SESSION_ID")));
    }

    @Bean
    org.springdoc.core.customizers.OpenApiCustomizer formRequestBodies() {
        return api -> {
            var credentials = new io.swagger.v3.oas.models.media.ObjectSchema();
            credentials.addProperty("username", new io.swagger.v3.oas.models.media.StringSchema());
            credentials.addProperty("password", new io.swagger.v3.oas.models.media.StringSchema().format("password"));
            credentials.addRequiredItem("username");
            credentials.addRequiredItem("password");
            api.getPaths().get("/login").setPost(new io.swagger.v3.oas.models.Operation()
                    .operationId("sessionLogin").addTagsItem("Authentication").summary("Sign in with session cookie")
                    .requestBody(new io.swagger.v3.oas.models.parameters.RequestBody().content(
                            new io.swagger.v3.oas.models.media.Content().addMediaType("application/x-www-form-urlencoded",
                                    new io.swagger.v3.oas.models.media.MediaType().schema(credentials))))
                    .responses(new io.swagger.v3.oas.models.responses.ApiResponses().addApiResponse("302",
                            new io.swagger.v3.oas.models.responses.ApiResponse().description("Redirect to dashboard or login error; CSRF required"))));
            api.getPaths().addPathItem("/logout", new io.swagger.v3.oas.models.PathItem().post(
                    new io.swagger.v3.oas.models.Operation().operationId("sessionLogout").addTagsItem("Authentication")
                            .summary("Invalidate session (CSRF required)")
                            .responses(new io.swagger.v3.oas.models.responses.ApiResponses().addApiResponse("302",
                                    new io.swagger.v3.oas.models.responses.ApiResponse().description("Redirect to login")))));
            // The Spring Security login contributor replaces the MVC login PathItem.
            var login = api.getPaths().get("/login");
            if (login != null && login.getGet() == null) {
                login.setGet(new io.swagger.v3.oas.models.Operation().operationId("loginPage")
                        .addTagsItem("Authentication").summary("Login HTML page")
                        .responses(new io.swagger.v3.oas.models.responses.ApiResponses().addApiResponse("200",
                                new io.swagger.v3.oas.models.responses.ApiResponse().description("HTML sign-in page"))));
            }
            api.getPaths().forEach((path, item) -> item.readOperationsMap().forEach((method, operation) -> {
            if (method != io.swagger.v3.oas.models.PathItem.HttpMethod.POST) return;
            if ("/login".equals(path) && operation.getRequestBody() != null) {
                var content = operation.getRequestBody().getContent();
                var media = content.values().iterator().next();
                operation.getRequestBody().setContent(new io.swagger.v3.oas.models.media.Content()
                        .addMediaType("application/x-www-form-urlencoded", media));
            } else if (operation.getRequestBody() == null && operation.getParameters() != null) {
                var schema = new io.swagger.v3.oas.models.media.ObjectSchema();
                var remaining = new java.util.ArrayList<io.swagger.v3.oas.models.parameters.Parameter>();
                for (var parameter : operation.getParameters()) {
                    if ("query".equals(parameter.getIn())) {
                        schema.addProperty(parameter.getName(), parameter.getSchema());
                        if (Boolean.TRUE.equals(parameter.getRequired())) schema.addRequiredItem(parameter.getName());
                    } else remaining.add(parameter);
                }
                if (schema.getProperties() != null && !schema.getProperties().isEmpty()) {
                    operation.setParameters(remaining);
                    operation.setRequestBody(new io.swagger.v3.oas.models.parameters.RequestBody().content(
                            new io.swagger.v3.oas.models.media.Content().addMediaType("application/x-www-form-urlencoded",
                                    new io.swagger.v3.oas.models.media.MediaType().schema(schema))));
                }
            }
            }));
        };
    }

    @Bean
    OperationCustomizer endpointResponseDescription() {
        return (operation, handler) -> {
            boolean body = handler.hasMethodAnnotation(ResponseBody.class)
                    || handler.getBeanType().isAnnotationPresent(RestController.class)
                    || org.springframework.http.ResponseEntity.class.isAssignableFrom(handler.getReturnType().getParameterType());
            operation.setDescription((body ? "Response body or file download." : "MVC endpoint: returns an HTML page or redirect; this is not a JSON REST operation.")
                    + " Existing role and ownership restrictions apply. POST/PUT/PATCH/DELETE require X-CSRF-TOKEN and the session cookie.");
            return operation;
        };
    }
}
