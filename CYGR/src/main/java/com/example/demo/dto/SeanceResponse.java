package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.demo.entity.Seance;
import com.example.demo.entity.Version;

public record SeanceResponse(
    Long id,
    LocalDateTime dateHeureDebut,
    BigDecimal prix,
    Version version,
    String versionLibelle,
    Long filmId,
    String filmNom,
    Long salleId,
    String salleNom,
    int placesRestantes
) {
    public static SeanceResponse from(Seance seance, int placesRestantes){
        return new SeanceResponse(
            seance.getId(),
            seance.getDateHeureDebut(),
            seance.getPrix(),
            seance.getVersion(),
            seance.getVersion().getLibelle(),
            seance.getFilm().getId(),
            seance.getFilm().getNom(),
            seance.getSalle().getId(),
            seance.getSalle().getNom(),
            placesRestantes
        );
    }
}
