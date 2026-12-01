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
            return true;                                   // admin : on laisse passer
        }
        if (session.getAttribute("clientId") == null) {
            response.sendRedirect(request.getContextPath() + "/login"); // pas connecté : page de connexion
        } else {
            response.sendRedirect(request.getContextPath() + "/");      // connecté mais pas admin : accueil
        }
        return false;                                      // on bloque
    }
}
