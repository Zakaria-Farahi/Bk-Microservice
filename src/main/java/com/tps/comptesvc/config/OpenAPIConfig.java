package com.tps.comptesvc.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI comptesvcAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Compte Service API")
                        .description("API REST pour la gestion des comptes bancaires")
                        .version("1.0")
                        .contact(new Contact()
                                .name("Votre Nom")
                                .email("votre.email@example.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("http://www.apache.org/licenses/LICENSE-2.0.html")));
    }
}