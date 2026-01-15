package com.xiangxun.config;

// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import springfox.documentation.builders.ApiInfoBuilder;
// import springfox.documentation.builders.PathSelectors;
// import springfox.documentation.builders.RequestHandlerSelectors;
// import springfox.documentation.oas.annotations.EnableOpenApi;
// import springfox.documentation.service.ApiInfo;
// import springfox.documentation.service.Contact;
// import springfox.documentation.spi.DocumentationType;
// import springfox.documentation.spring.web.plugins.Docket;

/**
 * Swagger配置类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
// @Configuration
// @EnableOpenApi
public class SwaggerConfig {

    /**
     * 创建API文档
     */
    // @Bean
    // public Docket createRestApi() {
    //     return new Docket(DocumentationType.OAS_30)
    //             .apiInfo(apiInfo())
    //             .select()
    //             // 扫描指定包中的API注解
    //             .apis(RequestHandlerSelectors.basePackage("com.xiangxun.controller"))
    //             // 扫描所有URL
    //             .paths(PathSelectors.any())
    //             .build();
    // }

    /**
     * API文档信息
     */
    // private ApiInfo apiInfo() {
    //     return new ApiInfoBuilder()
    //             .title("香薰设备物联网系统API")
    //             .description("香薰设备物联网系统后端API接口文档")
    //             .version("1.0.0")
    //             .contact(new Contact("xiangxun", "https://www.xiangxun.com", "info@xiangxun.com"))
    //             .build();
    // }

}