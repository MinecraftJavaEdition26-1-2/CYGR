package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.demo.entity.Screening;
import com.example.demo.entity.Version;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// @JsonProperty : les champs du JSON de l'API gardent leurs noms français
public record ScreeningRequest(
    @JsonProperty("dateHeureDebut") @NotNull(message = "La date et l'heure sont obligatoires") LocalDateTime startDateTime,
    @JsonProperty("prix") @NotNull(message = "Le prix est obligatoire") @Positive(message = "Le prix doit être supérieur à 0") BigDecimal price,
    @NotNull(message = "La version est obligatoire") Version version,
    @NotNull(message = "Le film est obligatoire") Long filmId,
    @JsonProperty("salleId") @NotNull(message = "La salle est obligatoire") Long roomId
) {
    public Screening toEntity(){
        Screening screening = new Screening();
        screening.setStartDateTime(startDateTime);
        screening.setPrice(price);
        screening.setVersion(version);
        return screening;
    }
}
