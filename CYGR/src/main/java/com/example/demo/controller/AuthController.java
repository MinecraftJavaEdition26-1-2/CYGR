package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.dto.InscriptionRequest;
import com.example.demo.entity.Client;
import com.example.demo.exception.RegleMetierException;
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
    public String login(@RequestParam String email, @RequestParam String motDePasse, HttpSession session, Model model) {
        // On vérifie si les infos du clients sont correctes
        try {
            // si les infos sont pas bonnes clientService.connecter va lever une regle metier exception
            // donc on passe dans le catch
            Client client = clientService.connecter(email, motDePasse);
            // Le client a réussi à se connecter donc on enregistre ses infos dans les cookies de sessions
            session.setAttribute("clientId", client.getId());
            session.setAttribute("clientNom", client.getPrenom());
            session.setAttribute("admin", client.isAdmin()); // lu par AdminInterceptor et les vues
            return "redirect:/";
        } catch (RegleMetierException e) {
            // échec : on réaffiche le formulaire avec un message
            model.addAttribute("erreur", e.getMessage());
            model.addAttribute("email", email);
            return "login/login";
        }
    }

    @GetMapping("/inscription")
    // Méthode qui affiche la page avec le formulaire d'inscription
    public String inscription(Model model) {
        model.addAttribute("inscription", new InscriptionRequest());
        return "login/inscription";
    }

    @PostMapping("/inscription")
    public String inscription(@Valid @ModelAttribute("inscription") InscriptionRequest dto, BindingResult erreurs, HttpSession session, Model model) {
        if (erreurs.hasErrors()) {
            // on réaffiche le formulaire avec les erreurs
            // Erreur type : ne pas mettre un champ obligatoire ou oublier le @ dans le mail
            return "login/inscription"; 
        }
        try {
            Client client = clientService.inscrire(dto);
            // compte créé : on connecte directement le client et on passe ses infos à la session
            session.setAttribute("clientId", client.getId());
            session.setAttribute("clientNom", client.getPrenom());
            session.setAttribute("admin", client.isAdmin());
            return "redirect:/";
        } catch (RegleMetierException e) {
            model.addAttribute("erreur", e.getMessage());
            return "login/inscription";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        // On détruit la session
        session.invalidate();
        return "redirect:/login";
    }
}
