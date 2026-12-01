package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;

import com.example.demo.controller.AdminInterceptor;

@Configuration
public class SecurityConfig {

    private final AdminInterceptor adminInterceptor;

    public WebConfig(AdminInterceptor adminInterceptor) {
        this.adminInterceptor = adminInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/clients/**", "/films/nouveau", "/films/*/modifier", "/films/*/supprimer");
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Force 10 (par défaut). Plus la valeur est élevée, plus le hash est lent à calculer.
        return new BCryptPasswordEncoder();
    }
}
