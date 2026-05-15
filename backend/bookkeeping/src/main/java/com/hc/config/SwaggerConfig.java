package com.hc.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author: 何超
 * @date: 2023-07-10 18:33
 * @description: OpenAPI配置类
 * http://ip:端口号/doc.html 访问
 */
@Configuration
public class SwaggerConfig {

    private static final Logger logger = LoggerFactory.getLogger(SwaggerConfig.class);

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("记账本api文档")
                        .version("v1.0")
                        .description("基于SpringBoot + Vue + UniAPP开发的记账本"));
    }
}
