package com.ebp.bootstrap.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI ebpOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Enterprise Business Platform API")
                .version("1.0.0")
                .description("EBP 统一接口文档，前端类型由此生成"));
    }
}
