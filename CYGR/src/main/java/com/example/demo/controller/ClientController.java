package com.example.demo.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.entity.Client;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.service.ClientService;
import com.example.demo.service.FilmService;
import com.example.demo.service.ReservationService;
import com.example.demo.entity.Reservation;



@Controller
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;
    private final ReservationService reservationService;
    private final FilmService filmService;

    public ClientController(ClientService clientService, ReservationService reservationService, FilmService filmService){
        this.clientService = clientService;
        this.reservationService = reservationService;
        this.filmService = filmService;
    }


    @GetMapping // GET /clients ou /clients?recherche=dupont
    public String list(@RequestParam(name = "recherche", required = false) String search, Model model) {
        model.addAttribute("clients", clientService.search(search));
        model.addAttribute("search", search);
        return "clients/list";     //affiche template/clients/list.html
    }

    @GetMapping("/{id}/modifier") // GET /clients/3/modifier
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("clients", clientService.findById(id));
        return "clients/form";
    }


    @GetMapping("/nouveau") // GET /clients/nouveau
    public String addForm(Model model) {
        model.addAttribute("clients", new Client());
        return "clients/form";
    }

    @PostMapping("/enregistrer") // POST /clients/enregistrer
    public String save(@ModelAttribute Client client) {
        clientService.save(client);
        return "redirect:/clients";
    }

    @PostMapping("/{id}/supprimer") // POST /clients/3/supprimer
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            clientService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Client supprimé");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/clients";
    }

    @GetMapping("/{id}") // GET /clients/3?filmId=2&date=2026-12-02
    public String detail(@PathVariable Long id,
                         @RequestParam(required = false) Long filmId,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                         Model model) {
        model.addAttribute("client", clientService.findById(id));
        model.addAttribute("screenings", reservationService.upcomingScreenings(filmId, date));
        model.addAttribute("films", filmService.findAll());   // pour la liste déroulante
        model.addAttribute("filmId", filmId);                  // pour garder le choix affiché
        model.addAttribute("date", date);
        return "clients/detail";
    }

    @PostMapping("/{id}/reserver") // POST /clients/3/reserver
    public String reserve(@PathVariable Long id, @RequestParam Long screeningId,
                          @RequestParam int seatCount, RedirectAttributes redirectAttributes) {
        try {
            Reservation r = reservationService.reserve(id, screeningId, seatCount);
            String message = "Réservation confirmée";
            if (Boolean.TRUE.equals(r.getFreeSeat())) {
                message += " : 1 place offerte grâce à la carte de fidélité !";
            }
            redirectAttributes.addFlashAttribute("success", message);
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/clients/" + id;
    }


    @PostMapping("/{id}/reservations/{reservationId}/annuler") // POST /clients/3/reservations/7/annuler
    public String cancel(@PathVariable Long id, @PathVariable Long reservationId,
                         RedirectAttributes redirectAttributes) {
        try {
            reservationService.cancel(id, reservationId);
            redirectAttributes.addFlashAttribute("success", "Réservation annulée, places libérées");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/clients/" + id;
    }



}
