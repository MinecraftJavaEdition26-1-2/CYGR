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
import com.example.demo.entity.Room;
import com.example.demo.entity.Screening;
import com.example.demo.entity.Version;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.service.FilmService;
import com.example.demo.service.RoomService;
import com.example.demo.service.ScreeningService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/seances")
public class ScreeningController {

    private final ScreeningService screeningService;
    private final FilmService filmService;
    private final RoomService roomService;

    public ScreeningController(ScreeningService screeningService, FilmService filmService, RoomService roomService){
        this.screeningService = screeningService;
        this.filmService = filmService;
        this.roomService = roomService;
    }

    @GetMapping
    public String list(Model model){
        List<Screening> screenings = screeningService.findAll();
        model.addAttribute("screenings", screenings);
        model.addAttribute("remainingSeats", screeningService.remainingSeatsByScreening(screenings));
        return "screenings/list";
    }

    // ?periode=jour|semaine : le paramètre et ses valeurs restent en français car ils sont visibles dans l'URL
    @GetMapping("/planning")
    public String schedule(@RequestParam(name = "periode", defaultValue = "jour") String period,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                           Model model){
        LocalDate day = (date != null) ? date : LocalDate.now();
        boolean week = period.equals("semaine");
        LocalDate start = week ? day.with(DayOfWeek.MONDAY) : day;
        LocalDate end = week ? start.plusDays(6) : day;

        Map<Room, List<Screening>> schedule = screeningService.getSchedule(start.atStartOfDay(), end.atTime(LocalTime.MAX));
        List<Screening> allScreenings = new ArrayList<>();
        for (List<Screening> roomScreenings : schedule.values()) {
            allScreenings.addAll(roomScreenings);
        }

        model.addAttribute("schedule", schedule);
        model.addAttribute("remainingSeats", screeningService.remainingSeatsByScreening(allScreenings));
        model.addAttribute("period", week ? "semaine" : "jour");
        model.addAttribute("date", day);
        model.addAttribute("start", start);
        model.addAttribute("end", end);
        model.addAttribute("previous", week ? day.minusWeeks(1) : day.minusDays(1));
        model.addAttribute("next", week ? day.plusWeeks(1) : day.plusDays(1));
        model.addAttribute("fr", Locale.FRENCH);
        return "screenings/schedule";
    }

    @GetMapping("/nouvelle")
    public String addForm(@RequestParam(required = false) Long filmId,
                          @RequestParam(name = "salleId", required = false) Long roomId,
                          Model model){
        model.addAttribute("screening", new Screening());
        model.addAttribute("filmId", filmId);
        model.addAttribute("roomId", roomId);
        addFormLists(model);
        return "screenings/form";
    }

    @GetMapping("/{id}/modifier")
    public String editForm(@PathVariable Long id, Model model){
        Screening screening = screeningService.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Séance introuvable"));
        model.addAttribute("screening", screening);
        model.addAttribute("filmId", screening.getFilm().getId());
        model.addAttribute("roomId", screening.getRoom().getId());
        addFormLists(model);
        return "screenings/form";
    }

    @PostMapping("/enregistrer")
    public String save(@Valid @ModelAttribute Screening screening, BindingResult result,
                       @RequestParam(required = false) Long filmId, @RequestParam(required = false) Long roomId,
                       Model model, RedirectAttributes redirectAttributes){
        if (filmId == null) {
            result.rejectValue("film", "required", "Le film est obligatoire");
        }
        if (roomId == null) {
            result.rejectValue("room", "required", "La salle est obligatoire");
        }

        if (!result.hasErrors()) {
            try {
                screeningService.save(screening, filmId, roomId);
                redirectAttributes.addFlashAttribute("success", "Séance enregistrée");
                return "redirect:/seances";
            } catch (BusinessRuleException e) {
                model.addAttribute("error", e.getMessage());
            }
        }

        model.addAttribute("filmId", filmId);
        model.addAttribute("roomId", roomId);
        addFormLists(model);
        return "screenings/form";
    }

    @PostMapping("/{id}/supprimer")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes){
        try {
            screeningService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Séance supprimée");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/seances";
    }

    private void addFormLists(Model model){
        model.addAttribute("films", filmService.findAll());
        model.addAttribute("rooms", roomService.findAll());
        model.addAttribute("versions", Version.values());
    }
}
