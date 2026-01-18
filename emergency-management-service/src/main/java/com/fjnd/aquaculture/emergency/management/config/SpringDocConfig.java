package com.fjnd.aquaculture.emergency.management.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc接口文档配置
 */
@Configuration
public class SpringDocConfig {

    @Bean
    public OpenAPI createRestApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("应急管理服务-接口文档")
                        .description("灾害预警、病害处置、执法调度等接口")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("应急管理系统")
                                .url("http://localhost:8082")
                                .email("support@example.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("http://www.apache.org/licenses/LICENSE-2.0.html")))
                .externalDocs(new io.swagger.v3.oas.models.ExternalDocumentation()
                        .description("应急管理服务Wiki")
                        .url("https://wiki.example.com/emergency-management"));
    }
}