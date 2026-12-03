package com.bazaarhub.backend.bootstrap.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * OpenAPI 3 / Swagger configuration for BazaarHub REST API.
 */
@Configuration
public class OpenApiConfig {

        public static final String SECURITY_SCHEME_NAME = "bearerAuth";

        @Value("${server.port:8080}")
        private String serverPort;

        @Value("${app.public-url:}")
        private String publicUrl;

        @Bean
        public OpenAPI customOpenAPI() {
                List<Server> servers = new ArrayList<>();
                if (publicUrl != null && !publicUrl.isBlank()) {
                        servers.add(new Server().url(publicUrl).description("Production Server"));
                }
                servers.add(new Server().url("http://localhost:" + serverPort).description("Local Development Server"));

                return new OpenAPI()
                                .info(new Info()
                                                .title("BazaarHub REST API")
                                                .description("Enterprise Multi-Vendor Marketplace Backend")
                                                .version("1.0.0")
                                                .contact(new Contact()
                                                                .name("BazaarHub Engineering Team")
                                                                .email("engineering@bazaarhub.com")
                                                                .url("https://bazaarhub.com"))
                                                .license(new License()
                                                                .name("Proprietary")
                                                                .url("https://bazaarhub.com/license")))
                                .servers(servers)
                                .components(new Components()
                                                .addSecuritySchemes(SECURITY_SCHEME_NAME,
                                                                new SecurityScheme()
                                                                                .name(SECURITY_SCHEME_NAME)
                                                                                .type(SecurityScheme.Type.HTTP)
                                                                                .scheme("bearer")
                                                                                .bearerFormat("JWT")
                                                                                .description("Provide a signed JWT Bearer access token to authorize requests. Format: Bearer <token>")));
        }
}