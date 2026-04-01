package com.destinodev.ecommerce;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Classe principal da aplicação E-commerce
 *
 * Inicia a aplicação Spring Boot com suporte para:
 * - Cache distribuído com Redis
 * - Processamento assíncrono
 * - Agendamento de tarefas
 *
 * @author Destinodev
 * @version 1.0.0
 */
@SpringBootApplication
@EnableCaching
@EnableAsync
@EnableScheduling
public class EcommerceApplication {

    /**
     * Ponto de entrada da aplicação
     *
     * @param args argumentos da linha de comando
     */
    public static void main(String[] args) {
        SpringApplication.run(EcommerceApplication.class, args);
    }

    /**
     * Configuração do OpenAPI (Swagger 3.0) para documentação da API
     *
     * @return configuração do OpenAPI
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("E-commerce API")
                        .version("1.0.0")
                        .description("API RESTful para gerenciamento de e-commerce integrada com serviços AWS")
                        .contact(new io.swagger.v3.oas.models.info.Contact()
                                .name("Destinodev")
                                .url("https://destinodev.com")));
    }
}
