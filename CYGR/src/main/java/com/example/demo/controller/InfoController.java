package com.example.demo.controller;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.entity.Client;
import com.example.demo.entity.Reservation;
import com.example.demo.service.CarteFideliteService;
import com.example.demo.service.ClientService;

import jakarta.servlet.http.HttpSession;

// Page « Info » du client connecté : son compte, sa carte de fidélité et ses réservations
@Controller
public class InfoController {

    private final ClientService clientService;

    public InfoController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/info") // GET /info (l'id du client vient de la session, jamais de l'URL)
    public String info(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Long clientId = (Long) session.getAttribute("clientId");
        if (clientId == null) {
            redirectAttributes.addFlashAttribute("erreur", "Connectez-vous pour voir vos informations");
            return "redirect:/login";
        }
        Client client = clientService.findById(clientId);
        // les plus récentes séances en premier
        List<Reservation> reservations = client.getReservations().stream()
                .sorted(Comparator.comparing((Reservation r) -> r.getSeance().getDateHeureDebut()).reversed())
                .toList();
        model.addAttribute("client", client);
        model.addAttribute("reservations", reservations);
        model.addAttribute("seuilPlaceOfferte", CarteFideliteService.SEUIL_PLACE_OFFERTE);
        return "compte/info";
    }
}
