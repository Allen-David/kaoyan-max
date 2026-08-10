package com.situ.kaoyanmax.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Knife4j / SpringDoc 文档配置
 */
@Configuration
public class Knife4jConfig {

    private static final String BEARER = "Bearer";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("考研辅助学习平台 API")
                        .description("题库刷题 / 模拟考试 / 学习计划 / 院校查询 / 经验社区 / 资料分享")
                        .version("1.0.0")
                        .contact(new Contact().name("kaoyan-max")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER))
                .schemaRequirement(BEARER, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .in(SecurityScheme.In.HEADER)
                        .name("Authorization"));
    }
}
