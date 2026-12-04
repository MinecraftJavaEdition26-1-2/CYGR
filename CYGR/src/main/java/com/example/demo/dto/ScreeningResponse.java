package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.demo.entity.Screening;
import com.example.demo.entity.Version;
import com.fasterxml.jackson.annotation.JsonProperty;

// @JsonProperty : les champs du JSON de l'API gardent leurs noms français
public record ScreeningResponse(
    Long id,
    @JsonProperty("dateHeureDebut") LocalDateTime startDateTime,
    @JsonProperty("prix") BigDecimal price,
    Version version,
    @JsonProperty("versionLibelle") String versionLabel,
    Long filmId,
    @JsonProperty("filmNom") String filmTitle,
    @JsonProperty("salleId") Long roomId,
    @JsonProperty("salleNom") String roomName,
    @JsonProperty("placesRestantes") int remainingSeats
) {
    public static ScreeningResponse from(Screening screening, int remainingSeats){
        return new ScreeningResponse(
            screening.getId(),
            screening.getStartDateTime(),
            screening.getPrice(),
            screening.getVersion(),
            screening.getVersion().getLabel(),
            screening.getFilm().getId(),
            screening.getFilm().getTitle(),
            screening.getRoom().getId(),
            screening.getRoom().getName(),
            remainingSeats
        );
    }
}
