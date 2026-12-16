package com.fundquest.digitalbanking.config;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@SecurityScheme(
    name = "Bearer",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT")
public class SwaggerConfig {

  @Value("${fundquest.api.base-url:http://localhost:8085}")
  private String baseUrl;

  @Bean
  public OpenAPI fundQuestOpenAPI() {
    return new OpenAPI()
        .info(
            new Info()
                .title("FundQuest Digital Banking API")
                .version("1.0.0")
                .description("Digital banking platform for FundQuest Microfinance Bank")
                .contact(
                    new Contact().name("FundQuest Engineering").email("engineering@fundquest.ng"))
                .license(new License().name("Internal").url("")))
        .servers(List.of(new Server().url(baseUrl).description("Base URL")));
  }
}
