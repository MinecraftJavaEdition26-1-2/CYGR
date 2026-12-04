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

import com.example.demo.dto.ScreeningRequest;
import com.example.demo.dto.ScreeningResponse;
import com.example.demo.entity.Screening;
import com.example.demo.service.ScreeningService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/seances")
public class ScreeningApiController {

    private final ScreeningService screeningService;

    public ScreeningApiController(ScreeningService screeningService){
        this.screeningService = screeningService;
    }

    @GetMapping
    public List<ScreeningResponse> list(@RequestParam(name = "salleId", required = false) Long roomId,
                                        @RequestParam(required = false) Long filmId){
        return screeningService.search(roomId, filmId).stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public ScreeningResponse get(@PathVariable Long id){
        return toResponse(find(id));
    }

    @PostMapping
    public ResponseEntity<ScreeningResponse> create(@Valid @RequestBody ScreeningRequest request){
        Screening screening = screeningService.save(request.toEntity(), request.filmId(), request.roomId());
        return ResponseEntity.created(URI.create("/api/v1/seances/" + screening.getId()))
                .body(toResponse(screening));
    }

    @PutMapping("/{id}")
    public ScreeningResponse update(@PathVariable Long id, @Valid @RequestBody ScreeningRequest request){
        find(id);
        Screening screening = request.toEntity();
        screening.setId(id);
        return toResponse(screeningService.save(screening, request.filmId(), request.roomId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        find(id);
        screeningService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Screening find(Long id){
        return screeningService.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Séance introuvable (id " + id + ")"));
    }

    private ScreeningResponse toResponse(Screening screening){
        return ScreeningResponse.from(screening, screeningService.remainingSeats(screening));
    }
}
