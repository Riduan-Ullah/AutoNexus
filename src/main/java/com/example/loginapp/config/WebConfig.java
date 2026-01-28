package com.example.loginapp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve static resources from /static directory
        // Files in src/main/resources/static/car/ will be accessible at /car/
        registry.addResourceHandler("/car/**")
                .addResourceLocations("classpath:/static/car/");
        
        // Serve parts images from /part/ path
        registry.addResourceHandler("/part/**")
                .addResourceLocations("classpath:/static/part/");
        
        // Serve service images from /service/ path
        registry.addResourceHandler("/service/**")
                .addResourceLocations("classpath:/static/service/");
        
        // Serve course images from /course/ path
        registry.addResourceHandler("/course/**")
                .addResourceLocations("classpath:/static/course/");
        
        // Generic static resource handler (default Spring Boot behavior)
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/");
    }
}
