package com.eventshop.orders.orders_service.api;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI ordersOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Orders API")
                        .description("Orders microservice for EventShop")
                        .version("v1.0"))
                .addServersItem(new Server()
                        .url("http://localhost:8082")
                        .description("Local"));
    }
}
