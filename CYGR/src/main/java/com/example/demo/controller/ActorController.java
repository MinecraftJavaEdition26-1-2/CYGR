package com.example.demo.controller;

import com.example.demo.entity.Actor;
import com.example.demo.entity.Film;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.service.ActorService;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
@RequestMapping("/acteurs")
public class ActorController {

    private final ActorService actorService;

    public ActorController(ActorService actorService){
        this.actorService = actorService;
    }

    @GetMapping
    public String list(Model model){
        model.addAttribute("actors", actorService.findAll());
        return "actors/list";
    }

    @GetMapping("/nouveau") // GET /acteurs/nouveau
    public String addForm(Model model) {
        model.addAttribute("actor", new Actor());
        return "actors/addForm";
    }

    @PostMapping("/enregistrer") // POST /acteurs/enregistrer
    public String save(@ModelAttribute Actor actor, RedirectAttributes redirectAttributes) {
        boolean isNew = actor.getId() == 0; // id est un long primitif : 0 = nouvel acteur
        try {
            actorService.save(actor);
            redirectAttributes.addFlashAttribute("success", isNew ? "Acteur ajouté" : "Acteur modifié");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/acteurs";
    }

    @GetMapping("/formulaireSupprimer") // GET /acteurs/formulaireSupprimer
    public String deleteForm(Model model) {
        model.addAttribute("actors", actorService.findAll());
        return "actors/deleteForm";
    }

    @PostMapping("/supprimer") // POST /acteurs/supprimer
    public String delete(@RequestParam long id, RedirectAttributes redirectAttributes) {
        try {
            actorService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Acteur supprimé");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/acteurs";
    }

    @GetMapping("/formulaireModifier") // GET /acteurs/formulaireModifier
    public String editForm(Model model) {
        model.addAttribute("actors", actorService.findAll());
        return "actors/editForm";
    }

    @GetMapping("/modifierActeur") // GET /acteurs/modifierActeur?id=...
    public String editActor(@RequestParam long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("actor", actorService.findById(id));
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/acteurs"; // acteur introuvable : retour à la liste avec le message
        }
        return "actors/editActor";
    }

    @GetMapping("/voirFilms") // GET /acteurs/voirFilms?id=...
    public String viewFilms(@RequestParam long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Actor actor = actorService.findById(id);
            List<Film> films = actor.getFilms();
            model.addAttribute("films", films);
            model.addAttribute("actor", actor);
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/acteurs";
        }
        return "actors/filmList"; // affiche templates/actors/filmList.html
    }

}