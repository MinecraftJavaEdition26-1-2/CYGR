package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.dto.RegistrationRequest;
import com.example.demo.entity.Client;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.service.ClientService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;


@Controller
public class AuthController {

    private final ClientService clientService;

    public AuthController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/login")
    // Renvoie sur la page de login
    public String login() {
        return "login/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password, HttpSession session, Model model) {
        // On vérifie si les infos du clients sont correctes
        try {
            // si les infos sont pas bonnes clientService.authenticate va lever une BusinessRuleException
            // donc on passe dans le catch
            Client client = clientService.authenticate(email, password);
            // Le client a réussi à se connecter donc on enregistre ses infos dans les cookies de sessions
            session.setAttribute("clientId", client.getId());
            session.setAttribute("clientName", client.getFirstName());
            session.setAttribute("admin", client.isAdmin()); // lu par AdminInterceptor et les vues
            return "redirect:/";
        } catch (BusinessRuleException e) {
            // échec : on réaffiche le formulaire avec un message
            model.addAttribute("error", e.getMessage());
            model.addAttribute("email", email);
            return "login/login";
        }
    }

    @GetMapping("/inscription")
    // Méthode qui affiche la page avec le formulaire d'inscription
    public String registerForm(Model model) {
        model.addAttribute("registration", new RegistrationRequest());
        return "login/register";
    }

    @PostMapping("/inscription")
    public String register(@Valid @ModelAttribute("registration") RegistrationRequest dto, BindingResult errors, HttpSession session, Model model) {
        if (errors.hasErrors()) {
            // on réaffiche le formulaire avec les erreurs
            // Erreur type : ne pas mettre un champ obligatoire ou oublier le @ dans le mail
            return "login/register";
        }
        try {
            Client client = clientService.register(dto);
            // compte créé : on connecte directement le client et on passe ses infos à la session
            session.setAttribute("clientId", client.getId());
            session.setAttribute("clientName", client.getFirstName());
            session.setAttribute("admin", client.isAdmin());
            return "redirect:/";
        } catch (BusinessRuleException e) {
            model.addAttribute("error", e.getMessage());
            return "login/register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        // On détruit la session
        session.invalidate();
        return "redirect:/login";
    }
}
