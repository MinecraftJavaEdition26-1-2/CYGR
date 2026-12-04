package com.example.demo.controller;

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
import com.example.demo.entity.Screening;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.service.FilmService;
import com.example.demo.service.ReservationService;

import jakarta.servlet.http.HttpSession;

// Réservation par le client connecté (son id vient de la session, jamais du formulaire)
@Controller
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final FilmService filmService;

    public ReservationController(ReservationService reservationService, FilmService filmService) {
        this.reservationService = reservationService;
        this.filmService = filmService;
    }

    @PostMapping("/{id}/annuler") // POST /reservations/7/annuler
    public String cancel(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Long clientId = (Long) session.getAttribute("clientId");
        if (clientId == null) {
            return "redirect:/login";
        }
        try {
            // le service vérifie que la réservation appartient bien à ce client
            reservationService.cancel(clientId, id);
            redirectAttributes.addFlashAttribute("success", "Réservation annulée, places libérées");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/info";
    }

    @GetMapping("/nouvelle") // GET /reservations/nouvelle?filmId=3&seanceId=12 (seanceId facultatif : séance présélectionnée)
    public String reservationForm(@RequestParam Long filmId, @RequestParam(name = "seanceId", required = false) Long screeningId,
                                  HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (session.getAttribute("clientId") == null) {
            redirectAttributes.addFlashAttribute("error", "Connectez-vous pour réserver");
            return "redirect:/login";
        }
        try {
            model.addAttribute("film", filmService.findById(filmId));
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/films";
        }

        List<Screening> screenings = reservationService.upcomingScreenings(filmId, null);
        // places restantes de chaque séance, pour les afficher dans la liste
        Map<Long, Integer> remainingSeats = new HashMap<>();
        for (Screening screening : screenings) {
            remainingSeats.put(screening.getId(), reservationService.remainingSeats(screening));
        }
        model.addAttribute("screenings", screenings);
        model.addAttribute("screeningId", screeningId);
        model.addAttribute("remainingSeats", remainingSeats);
        return "reservations/new";
    }

    @PostMapping // POST /reservations
    public String reserve(@RequestParam Long filmId, @RequestParam Long screeningId, @RequestParam int seatCount,
                          HttpSession session, RedirectAttributes redirectAttributes) {
        Long clientId = (Long) session.getAttribute("clientId");
        if (clientId == null) {
            redirectAttributes.addFlashAttribute("error", "Connectez-vous pour réserver");
            return "redirect:/login";
        }
        try {
            Reservation r = reservationService.reserve(clientId, screeningId, seatCount);
            String message = "Réservation confirmée";
            if (Boolean.TRUE.equals(r.getFreeSeat())) {
                message += " : 1 place offerte grâce à la carte de fidélité !";
            }
            redirectAttributes.addFlashAttribute("success", message);
            return "redirect:/films/detail?id=" + filmId;
        } catch (BusinessRuleException e) {
            // règle métier refusée (complet, âge...) : on revient sur le formulaire avec le message
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/reservations/nouvelle?filmId=" + filmId + "&seanceId=" + screeningId;
        }
    }
}
