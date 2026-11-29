package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.demo.entity.Seance;
import com.example.demo.entity.Version;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SeanceRequest(
    @NotNull(message = "La date et l'heure sont obligatoires") LocalDateTime dateHeureDebut,
    @NotNull(message = "Le prix est obligatoire") @Positive(message = "Le prix doit être supérieur à 0") BigDecimal prix,
    @NotNull(message = "La version est obligatoire") Version version,
    @NotNull(message = "Le film est obligatoire") Long filmId,
    @NotNull(message = "La salle est obligatoire") Long salleId
) {
    public Seance toEntity(){
        Seance seance = new Seance();
        seance.setDateHeureDebut(dateHeureDebut);
        seance.setPrix(prix);
        seance.setVersion(version);
        return seance;
    }
}
