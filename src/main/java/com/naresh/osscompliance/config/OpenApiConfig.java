package com.naresh.osscompliance.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI ossComplianceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("OSS License Compliance & Vulnerability Intelligence API")
                .version("v1")
                .description("Ingest CycloneDX SBOMs, enforce license policy and match known vulnerabilities")
                .contact(new Contact().name("Naresh Nagula")));
    }
}
