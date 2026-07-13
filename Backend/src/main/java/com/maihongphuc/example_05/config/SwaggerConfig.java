// package com.maihongphuc.example_05.config;

// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;

// import io.swagger.v3.oas.models.OpenAPI;
// import io.swagger.v3.oas.models.info.Info;
// import io.swagger.v3.oas.models.info.Contact;
// import io.swagger.v3.oas.models.info.License;
// import io.swagger.v3.oas.models.security.SecurityScheme;
// import io.swagger.v3.oas.models.security.SecurityRequirement;
// import io.swagger.v3.oas.models.Components;

// @Configuration
// public class SwaggerConfig {

//     @Bean
//     public OpenAPI springShopOpenAPI() {
//         final String securitySchemeName = "bearerAuth";

//         return new OpenAPI()
//             .info(new Info()
//                 .title("E-Commerce Application")
//                 .description("E-Commerce app documentation")
//                 .version("v1.0.0")
//                 .contact(new Contact()
//                     .name("Tran Man")
//                     .email("tranman@thiu.edu.vn")
//                     .url("http://localhost:8080/swagger-ui/index.html"))
//                 .license(new License().name("MIT License")))
            
//             // 🛡️ Thêm phần bảo mật JWT
//             .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
//             .components(new Components()
//                 .addSecuritySchemes(securitySchemeName,
//                     new SecurityScheme()
//                         .name(securitySchemeName)
//                         .type(SecurityScheme.Type.HTTP)
//                         .scheme("bearer")
//                         .bearerFormat("JWT")));
//     }
// }
