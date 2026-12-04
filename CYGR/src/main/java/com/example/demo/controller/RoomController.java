package com.example.demo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.demo.entity.Room;
import com.example.demo.entity.Screening;
import java.util.List;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.service.RoomService;
import com.example.demo.service.ScreeningService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/salles")
public class RoomController {

    private final RoomService roomService;
    private final ScreeningService screeningService;

    public RoomController(RoomService roomService, ScreeningService screeningService){
        this.roomService = roomService;
        this.screeningService = screeningService;
    }

    @GetMapping
    public String list(Model model){
        model.addAttribute("rooms", roomService.findAll());
        return "rooms/list";
    }

    @GetMapping("/nouvelle")
    public String addForm(Model model){
        model.addAttribute("room", new Room());
        return "rooms/form";
    }

    @GetMapping("/{id}/modifier")
    public String editForm(@PathVariable Long id, Model model){
        Room room = roomService.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Salle introuvable"));
        model.addAttribute("room", room);
        return "rooms/form";
    }

    @PostMapping("/enregistrer")
    public String save(@Valid @ModelAttribute Room room, BindingResult result, Model model){
        if (result.hasErrors()) {
            return "rooms/form";
        }
        try {
            Room savedRoom = roomService.save(room);
            return "redirect:/salles/" + savedRoom.getId();
        } catch (BusinessRuleException e) {
            model.addAttribute("error", e.getMessage());
            return "rooms/form";
        }
    }

    @PostMapping("/{id}/supprimer")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes){
        try {
            roomService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Salle supprimée");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/salles";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model){
        Room room = roomService.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Salle introuvable"));
        model.addAttribute("room", room);
        List<Screening> screenings = screeningService.findByRoom(id);
        model.addAttribute("screenings", screenings);
        model.addAttribute("remainingSeats", screeningService.remainingSeatsByScreening(screenings));
        return "rooms/detail";
    }
}
