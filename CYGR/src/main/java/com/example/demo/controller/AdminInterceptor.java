package com.example.demo.controller;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// Appelé avant le contrôleur pour les URL déclarées dans WebConfig
@Component
public class AdminInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession();
        if (Boolean.TRUE.equals(session.getAttribute("admin"))) {
            // Le user est on admin on accepte qu'il accède à la donnée
            return true;
        }
        if (session.getAttribute("clientId") == null) {
            // Le user n'est pas connecté on l'envoie sur la page de connexion
            response.sendRedirect(request.getContextPath() + "/login"); 
        } else {
            // Le user est connecté mais pas admin on l'envoie sur les films à l'affiche au lieu de le déco
            response.sendRedirect(request.getContextPath() + "/");  
        }
        // On bloque la requete
        return false;
    }
}
