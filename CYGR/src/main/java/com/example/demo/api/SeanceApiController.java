package com.example.demo.api;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.SeanceRequest;
import com.example.demo.dto.SeanceResponse;
import com.example.demo.entity.Seance;
import com.example.demo.service.SeanceService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/seances")
public class SeanceApiController {

    private final SeanceService seanceService;

    public SeanceApiController(SeanceService seanceService){
        this.seanceService = seanceService;
    }

    @GetMapping
    public List<SeanceResponse> lister(@RequestParam(required = false) Long salleId,
                                       @RequestParam(required = false) Long filmId){
        return seanceService.rechercher(salleId, filmId).stream().map(this::versResponse).toList();
    }

    @GetMapping("/{id}")
    public SeanceResponse lire(@PathVariable Long id){
        return versResponse(trouver(id));
    }

    @PostMapping
    public ResponseEntity<SeanceResponse> creer(@Valid @RequestBody SeanceRequest request){
        Seance seance = seanceService.enregistrer(request.toEntity(), request.filmId(), request.salleId());
        return ResponseEntity.created(URI.create("/api/v1/seances/" + seance.getId()))
                .body(versResponse(seance));
    }

    @PutMapping("/{id}")
    public SeanceResponse modifier(@PathVariable Long id, @Valid @RequestBody SeanceRequest request){
        trouver(id);
        Seance seance = request.toEntity();
        seance.setId(id);
        return versResponse(seanceService.enregistrer(seance, request.filmId(), request.salleId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id){
        trouver(id);
        seanceService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    private Seance trouver(Long id){
        return seanceService.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Séance introuvable (id " + id + ")"));
    }

    private SeanceResponse versResponse(Seance seance){
        return SeanceResponse.from(seance, seanceService.placesRestantes(seance));
    }
}
