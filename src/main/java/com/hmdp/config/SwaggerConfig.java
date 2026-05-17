package com.hmdp.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("黑马点评 API 文档")
                        .description("黑马点评（HMDianPing）项目接口文档，提供店铺查询、优惠券秒杀、探店笔记、好友关注等功能")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("虎哥")
                                .email("huge@hmdp.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .externalDocs(new ExternalDocumentation()
                        .description("项目 Wiki")
                        .url("https://github.com/hmdp"));
    }

    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group("全部接口")
                .pathsToMatch("/**")
                .build();
    }

    @Bean
    public GroupedOpenApi shopApi() {
        return GroupedOpenApi.builder()
                .group("商铺管理")
                .pathsToMatch("/shop/**", "/shop-type/**")
                .build();
    }

    @Bean
    public GroupedOpenApi voucherApi() {
        return GroupedOpenApi.builder()
                .group("优惠券秒杀")
                .pathsToMatch("/voucher/**", "/voucher-order/**")
                .build();
    }

    @Bean
    public GroupedOpenApi userApi() {
        return GroupedOpenApi.builder()
                .group("用户服务")
                .pathsToMatch("/user/**")
                .build();
    }

    @Bean
    public GroupedOpenApi blogApi() {
        return GroupedOpenApi.builder()
                .group("探店笔记")
                .pathsToMatch("/blog/**", "/blog-comments/**")
                .build();
    }

    @Bean
    public GroupedOpenApi followApi() {
        return GroupedOpenApi.builder()
                .group("好友关注")
                .pathsToMatch("/follow/**")
                .build();
    }

    @Bean
    public GroupedOpenApi uploadApi() {
        return GroupedOpenApi.builder()
                .group("文件上传")
                .pathsToMatch("/upload/**")
                .build();
    }
}
