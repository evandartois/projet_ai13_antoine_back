package com.example.chatappback.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.filter.HiddenHttpMethodFilter;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private AdminInterceptor adminInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/admin-dashboard/**", "/admin-dashboard", "/admin/**"); // ou autres routes admin
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
            .allowedOrigins("http://172.20.10.4:5173")
                .allowCredentials(true)
                .allowedMethods("*")
                 .allowedHeaders("*");
    }
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/files/audio/**")
                .addResourceLocations("file:uploads/audio/");

        registry.addResourceHandler("/avatars/**")
                .addResourceLocations("file:uploads/avatars/");

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleError(Exception e) {
        e.printStackTrace();
        return ResponseEntity.status(500).body("Erreur serveur : " + e.getMessage());
    }

    @Bean
    public HiddenHttpMethodFilter hiddenHttpMethodFilter() {
        return new HiddenHttpMethodFilter();
    }
}
