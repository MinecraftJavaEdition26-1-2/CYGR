package com.example.demo.controller;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.demo.entity.Salle;
import com.example.demo.entity.Seance;
import com.example.demo.entity.Version;
import com.example.demo.exception.RegleMetierException;
import com.example.demo.service.FilmService;
import com.example.demo.service.SalleService;
import com.example.demo.service.SeanceService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/seances")
public class SeanceController {

    private final SeanceService seanceService;
    private final FilmService filmService;
    private final SalleService salleService;

    public SeanceController(SeanceService seanceService, FilmService filmService, SalleService salleService){
        this.seanceService = seanceService;
        this.filmService = filmService;
        this.salleService = salleService;
    }

    @GetMapping
    public String liste(Model model){
        List<Seance> seances = seanceService.findAll();
        model.addAttribute("seances", seances);
        model.addAttribute("places", seanceService.placesRestantesParSeance(seances));
        return "seances/liste";
    }

    @GetMapping("/planning")
    public String planning(@RequestParam(defaultValue = "jour") String periode,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                           Model model){
        LocalDate jour = (date != null) ? date : LocalDate.now();
        boolean semaine = periode.equals("semaine");
        LocalDate debut = semaine ? jour.with(DayOfWeek.MONDAY) : jour;
        LocalDate fin = semaine ? debut.plusDays(6) : jour;

        Map<Salle, List<Seance>> planning = seanceService.planning(debut.atStartOfDay(), fin.atTime(LocalTime.MAX));
        List<Seance> toutesLesSeances = new ArrayList<>();
        for (List<Seance> seancesDeLaSalle : planning.values()) {
            toutesLesSeances.addAll(seancesDeLaSalle);
        }

        model.addAttribute("planning", planning);
        model.addAttribute("places", seanceService.placesRestantesParSeance(toutesLesSeances));
        model.addAttribute("periode", semaine ? "semaine" : "jour");
        model.addAttribute("date", jour);
        model.addAttribute("debut", debut);
        model.addAttribute("fin", fin);
        model.addAttribute("precedent", semaine ? jour.minusWeeks(1) : jour.minusDays(1));
        model.addAttribute("suivant", semaine ? jour.plusWeeks(1) : jour.plusDays(1));
        model.addAttribute("fr", Locale.FRENCH);
        return "seances/planning";
    }

    @GetMapping("/nouvelle")
    public String nouvelle(@RequestParam(required = false) Long filmId, @RequestParam(required = false) Long salleId,
                           Model model){
        model.addAttribute("seance", new Seance());
        model.addAttribute("filmId", filmId);
        model.addAttribute("salleId", salleId);
        ajouterListes(model);
        return "seances/formulaire";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model){
        Seance seance = seanceService.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Séance introuvable"));
        model.addAttribute("seance", seance);
        model.addAttribute("filmId", seance.getFilm().getId());
        model.addAttribute("salleId", seance.getSalle().getId());
        ajouterListes(model);
        return "seances/formulaire";
    }

    @PostMapping("/enregistrer")
    public String enregistrer(@Valid @ModelAttribute Seance seance, BindingResult resultat,
                              @RequestParam(required = false) Long filmId, @RequestParam(required = false) Long salleId,
                              Model model, RedirectAttributes redirectAttributes){
        if (filmId == null) {
            resultat.rejectValue("film", "obligatoire", "Le film est obligatoire");
        }
        if (salleId == null) {
            resultat.rejectValue("salle", "obligatoire", "La salle est obligatoire");
        }

        if (!resultat.hasErrors()) {
            try {
                seanceService.enregistrer(seance, filmId, salleId);
                redirectAttributes.addFlashAttribute("succes", "Séance enregistrée");
                return "redirect:/seances";
            } catch (RegleMetierException e) {
                model.addAttribute("erreur", e.getMessage());
            }
        }

        model.addAttribute("filmId", filmId);
        model.addAttribute("salleId", salleId);
        ajouterListes(model);
        return "seances/formulaire";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes){
        try {
            seanceService.supprimer(id);
            redirectAttributes.addFlashAttribute("succes", "Séance supprimée");
        } catch (RegleMetierException e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/seances";
    }

    private void ajouterListes(Model model){
        model.addAttribute("films", filmService.findAll());
        model.addAttribute("salles", salleService.findAll());
        model.addAttribute("versions", Version.values());
    }
}
