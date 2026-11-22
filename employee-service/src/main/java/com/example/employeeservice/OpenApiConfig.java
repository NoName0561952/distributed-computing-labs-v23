package com.example.employeeservice;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI employeeSystemOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Employee System API")
                        .description("API для управления сотрудниками (Вариант 23)")
                        .version("1.0.0"));
    }
}