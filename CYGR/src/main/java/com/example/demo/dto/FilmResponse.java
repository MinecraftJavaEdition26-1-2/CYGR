package com.example.demo.dto;

import com.example.demo.entity.Film;
import com.fasterxml.jackson.annotation.JsonProperty;

// @JsonProperty : les champs du JSON de l'API gardent leurs noms français
public record FilmResponse(
    @JsonProperty("nom") String title,
    @JsonProperty("anneeSortie") Integer releaseYear,
    String synopsis,
    Integer age,
    @JsonProperty("affiche") String poster,
    @JsonProperty("duree") Integer duration
) {
    public static FilmResponse from(Film f) {
        // tous les champs que vont retourner nos appels API
        return new FilmResponse(
            f.getTitle(),
            f.getReleaseYear(),
            f.getSynopsis(),
            f.getAge(),
            f.getPoster(),
            f.getDuration()
        );
    }
}
