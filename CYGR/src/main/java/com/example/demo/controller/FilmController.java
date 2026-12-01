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

import com.example.demo.entity.Acteur;
import com.example.demo.entity.Film;
import com.example.demo.entity.Seance;
import com.example.demo.exception.RegleMetierException;
import com.example.demo.service.FilmService;
import com.example.demo.service.ActeurService;
import com.example.demo.service.SeanceService;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;





@Controller 
@RequestMapping("/films")
public class FilmController {
    
    private final FilmService filmService;
    private final ActeurService acteurService;
    private final SeanceService seanceService;

    public FilmController(FilmService filmService, ActeurService acteurService, SeanceService seanceService){
        this.filmService = filmService;
        this.acteurService = acteurService;
        this.seanceService = seanceService;
    }

    @GetMapping //GET /films
    public String liste(Model model){
        model.addAttribute("films", filmService.findAll());
        return "films/liste"; //affiche template/films/liste.html
    }

    @GetMapping("/detail") // GET /films/detail?id=...
    public String detail(@RequestParam long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("film", filmService.findById(id));
            List<Seance> seances = seanceService.findByFilm(id);
            model.addAttribute("seances", seances);
            model.addAttribute("places", seanceService.placesRestantesParSeance(seances));
        } catch (RegleMetierException e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/films"; // film introuvable : retour à la liste avec le message
        }
        return "films/detail";
    }

    @GetMapping("/nouveau") // GET /films/nouveau
    public String nouveau(Model model) {
        model.addAttribute("film", new Film());
        return "films/formulaireAjout";
    }

    @PostMapping("/enregistrer") // POST /films/enregistrer
    public String enregistrer(@ModelAttribute Film film, @RequestParam(required = false) List<Long> idActeurs,
                              RedirectAttributes redirectAttributes) {
        boolean creation = film.getId() == null; // pas encore d'id = nouveau film
        try{
            if (creation) {
                filmService.enregistrer(film);
            } else {
                // On ne sauvegarde pas "film" tel quel : on met à jour le film existant
                // avec les champs du formulaire et les acteurs cochés.
                filmService.modifier(film.getId(), film, idActeurs);
            }
            redirectAttributes.addFlashAttribute("succes", creation ? "Film ajouté" : "Film modifié");
        }catch (RegleMetierException e){
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/films";
    }

    @GetMapping("/formulaireSupprimer") // GET /films/formulaireSupprimer
    public String formulaireSupprimer(Model model) {
        model.addAttribute("films", filmService.findAll());
        return "films/formulaireSupprimer";
    }

    @PostMapping("/supprimer") // POST /films/supprimer
    public String supprimer(@RequestParam long id, RedirectAttributes redirectAttributes) {
        try {
            filmService.deleteById(id);
            redirectAttributes.addFlashAttribute("succes", "Film supprimé");
        } catch (RegleMetierException e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/films";
    }

    @GetMapping("/formulaireModifier") // GET /films/formulaireModifier
    public String formulaireModifier(Model model) {
        model.addAttribute("films", filmService.findAll());
        return "films/formulaireModifier";
    }

    @GetMapping("/modifierFilm") // GET /films/modifierFilm?id=...
    public String modifierFilm(@RequestParam long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Film film = filmService.findById(id);
            Set<Long> idsActeursFilm = film.getActeurs().stream().map(Acteur::getId).collect(Collectors.toSet());
            // tous les acteurs, ceux du film en premier, puis par ordre alphabétique
            List<Acteur> acteurs = acteurService.findAll().stream()
                .sorted(Comparator.comparing((Acteur a) -> !idsActeursFilm.contains(a.getId()))
                    .thenComparing(Acteur::getNom, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(Acteur::getPrenom, String.CASE_INSENSITIVE_ORDER))
                .toList();
            model.addAttribute("film", film);
            model.addAttribute("acteurs", acteurs);
            model.addAttribute("idsActeursFilm", idsActeursFilm);
        } catch (RegleMetierException e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/films";
        }
        return "films/modifierFilm";
    }

    @GetMapping("/rechercher") // GET /films/rechercher?nom=...
    public String rechercher(@RequestParam String nom, Model model) {
        List<Film> films = filmService.rechercherParNom(nom);
        model.addAttribute("films", films);
        return "films/liste";
    }
    
    
    
    

}
