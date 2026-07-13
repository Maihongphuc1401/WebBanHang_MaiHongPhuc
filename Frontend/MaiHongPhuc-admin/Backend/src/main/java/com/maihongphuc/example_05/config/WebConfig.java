package com.maihongphuc.example_05.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // ⚙️ Cho phép truy cập thư mục ảnh
        registry.addResourceHandler("/assets/images/product/**")
                .addResourceLocations("file:src/main/resources/assets/images/product/");
    }
}
