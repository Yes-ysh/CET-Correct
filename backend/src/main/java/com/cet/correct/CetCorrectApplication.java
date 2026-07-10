package com.cet.correct;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class CetCorrectApplication implements WebMvcConfigurer {

    public static void main(String[] args) {
        SpringApplication.run(CetCorrectApplication.class, args);
        System.out.println("\n===============================================");
        System.out.println("  四六级备考平台后端启动成功!");
        System.out.println("  接口地址: http://localhost:8080/api");
        System.out.println("  H2控制台:  http://localhost:8080/api/h2-console");
        System.out.println("===============================================\n");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
