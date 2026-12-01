package com.example.demo.controller;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.entity.Reservation;
import com.example.demo.entity.Seance;
import com.example.demo.exception.RegleMetierException;
import com.example.demo.service.ClientService;
import com.example.demo.service.FilmService;
import com.example.demo.service.ReservationService;

import jakarta.servlet.http.HttpSession;

// Réservation par le client connecté (son id vient de la session, jamais du formulaire)
@Controller
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final FilmService filmService;
    private final ClientService clientService;

    public ReservationController(ReservationService reservationService, FilmService filmService,
                                 ClientService clientService) {
        this.reservationService = reservationService;
        this.filmService = filmService;
        this.clientService = clientService;
    }

    @GetMapping // GET /reservations : les réservations du client connecté
    public String mesReservations(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Long clientId = (Long) session.getAttribute("clientId");
        if (clientId == null) {
            redirectAttributes.addFlashAttribute("erreur", "Connectez-vous pour voir vos réservations");
            return "redirect:/login";
        }
        // les plus récentes séances en premier
        List<Reservation> reservations = clientService.findById(clientId).getReservations().stream()
                .sorted(Comparator.comparing((Reservation r) -> r.getSeance().getDateHeureDebut()).reversed())
                .toList();
        model.addAttribute("reservations", reservations);
        return "reservations/mes-reservations";
    }

    @PostMapping("/{id}/annuler") // POST /reservations/7/annuler
    public String annuler(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Long clientId = (Long) session.getAttribute("clientId");
        if (clientId == null) {
            return "redirect:/login";
        }
        try {
            // le service vérifie que la réservation appartient bien à ce client
            reservationService.annuler(clientId, id);
            redirectAttributes.addFlashAttribute("succes", "Réservation annulée, places libérées");
        } catch (RegleMetierException e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/reservations";
    }

    @GetMapping("/nouvelle") // GET /reservations/nouvelle?filmId=3&seanceId=12 (seanceId facultatif : séance présélectionnée)
    public String nouvelle(@RequestParam Long filmId, @RequestParam(required = false) Long seanceId,
                           HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (session.getAttribute("clientId") == null) {
            redirectAttributes.addFlashAttribute("erreur", "Connectez-vous pour réserver");
            return "redirect:/login";
        }
        try {
            model.addAttribute("film", filmService.findById(filmId));
        } catch (RegleMetierException e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/films";
        }

        List<Seance> seances = reservationService.seancesAVenir(filmId, null);
        // places restantes de chaque séance, pour les afficher dans la liste
        Map<Long, Integer> placesRestantes = new HashMap<>();
        for (Seance seance : seances) {
            placesRestantes.put(seance.getId(), reservationService.placesRestantes(seance));
        }
        model.addAttribute("seances", seances);
        model.addAttribute("seanceId", seanceId);
        model.addAttribute("placesRestantes", placesRestantes);
        return "reservations/nouvelle";
    }

    @PostMapping // POST /reservations
    public String reserver(@RequestParam Long filmId, @RequestParam Long seanceId, @RequestParam int nombrePlaces,
                           HttpSession session, RedirectAttributes redirectAttributes) {
        Long clientId = (Long) session.getAttribute("clientId");
        if (clientId == null) {
            redirectAttributes.addFlashAttribute("erreur", "Connectez-vous pour réserver");
            return "redirect:/login";
        }
        try {
            Reservation r = reservationService.reserver(clientId, seanceId, nombrePlaces);
            String message = "Réservation confirmée";
            if (Boolean.TRUE.equals(r.getPlaceOfferte())) {
                message += " : 1 place offerte grâce à la carte de fidélité !";
            }
            redirectAttributes.addFlashAttribute("succes", message);
            return "redirect:/films/detail?id=" + filmId;
        } catch (RegleMetierException e) {
            // règle métier refusée (complet, âge...) : on revient sur le formulaire avec le message
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/reservations/nouvelle?filmId=" + filmId + "&seanceId=" + seanceId;
        }
    }
}
