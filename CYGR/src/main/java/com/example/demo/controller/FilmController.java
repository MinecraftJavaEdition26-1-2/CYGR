package com.example.demo.controller;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.demo.entity.Actor;
import com.example.demo.entity.Film;
import com.example.demo.entity.Screening;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.service.FilmService;
import com.example.demo.service.ActorService;
import com.example.demo.service.ScreeningService;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;





@Controller
@RequestMapping("/films")
public class FilmController {

    private final FilmService filmService;
    private final ActorService actorService;
    private final ScreeningService screeningService;

    public FilmController(FilmService filmService, ActorService actorService, ScreeningService screeningService){
        this.filmService = filmService;
        this.actorService = actorService;
        this.screeningService = screeningService;
    }

    @GetMapping //GET /films
    public String list(Model model){
        model.addAttribute("films", filmService.findAll());
        return "films/list"; //affiche template/films/list.html
    }

    @GetMapping("/detail") // GET /films/detail?id=...
    public String detail(@RequestParam long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("film", filmService.findById(id));
            List<Screening> screenings = screeningService.findByFilm(id);
            model.addAttribute("screenings", screenings);
            model.addAttribute("remainingSeats", screeningService.remainingSeatsByScreening(screenings));
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/films"; // film introuvable : retour à la liste avec le message
        }
        return "films/detail";
    }

    @GetMapping("/nouveau") // GET /films/nouveau
    public String addForm(Model model) {
        model.addAttribute("film", new Film());
        return "films/addForm";
    }

    @PostMapping("/enregistrer") // POST /films/enregistrer
    public String save(@ModelAttribute Film film, @RequestParam(required = false) List<Long> actorIds,
                       RedirectAttributes redirectAttributes) {
        boolean isNew = film.getId() == null; // pas encore d'id = nouveau film
        try{
            if (isNew) {
                filmService.save(film);
            } else {
                // On ne sauvegarde pas "film" tel quel : on met à jour le film existant
                // avec les champs du formulaire et les acteurs cochés.
                filmService.update(film.getId(), film, actorIds);
            }
            redirectAttributes.addFlashAttribute("success", isNew ? "Film ajouté" : "Film modifié");
        }catch (BusinessRuleException e){
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/films";
    }

    @GetMapping("/formulaireSupprimer") // GET /films/formulaireSupprimer
    public String deleteForm(Model model) {
        model.addAttribute("films", filmService.findAll());
        return "films/deleteForm";
    }

    @PostMapping("/supprimer") // POST /films/supprimer
    public String delete(@RequestParam long id, RedirectAttributes redirectAttributes) {
        try {
            filmService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Film supprimé");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/films";
    }

    @GetMapping("/formulaireModifier") // GET /films/formulaireModifier
    public String editForm(Model model) {
        model.addAttribute("films", filmService.findAll());
        return "films/editForm";
    }

    @GetMapping("/modifierFilm") // GET /films/modifierFilm?id=...
    public String editFilm(@RequestParam long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Film film = filmService.findById(id);
            Set<Long> filmActorIds = film.getActors().stream().map(Actor::getId).collect(Collectors.toSet());
            // tous les acteurs, ceux du film en premier, puis par ordre alphabétique
            List<Actor> actors = actorService.findAll().stream()
                .sorted(Comparator.comparing((Actor a) -> !filmActorIds.contains(a.getId()))
                    .thenComparing(Actor::getLastName, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(Actor::getFirstName, String.CASE_INSENSITIVE_ORDER))
                .toList();
            model.addAttribute("film", film);
            model.addAttribute("actors", actors);
            model.addAttribute("filmActorIds", filmActorIds);
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/films";
        }
        return "films/editFilm";
    }

    @GetMapping("/rechercher") // GET /films/rechercher?nom=...
    public String search(@RequestParam("nom") String title, Model model) {
        List<Film> films = filmService.searchByTitle(title);
        model.addAttribute("films", films);
        return "films/list";
    }





}
