package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.example.demo.controller.AdminInterceptor;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AdminInterceptor adminInterceptor;

    public WebConfig(AdminInterceptor adminInterceptor) {
        this.adminInterceptor = adminInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminInterceptor)
                // tout est réservé à l'admin (ajout, modification, suppression)...
                .addPathPatterns("/films/**", "/acteurs/**", "/salles/**", "/seances/**",
                        "/clients/**") // gestion des clients : entièrement réservée à l'admin
                // ...sauf les pages de consultation, ouvertes à tous.
                // Une nouvelle page publique (liste, fiche) doit être ajoutée ici.
                .excludePathPatterns(
                        "/films", "/films/detail", "/films/rechercher",
                        "/acteurs", "/acteurs/voirFilms",
                        "/salles", "/salles/{id:[0-9]+}", "/seances", "/seances/planning");
    }
}
