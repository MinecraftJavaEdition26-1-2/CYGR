package com.example.demo.dto;

import com.example.demo.entity.Film;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// @JsonProperty : les champs du JSON de l'API gardent leurs noms français
public record FilmRequest(
    @NotNull Long id,
    @JsonProperty("nom") @NotBlank String title,
    @JsonProperty("anneeSortie") @NotNull Integer releaseYear,
    @NotBlank String synopsis,
    @NotNull Integer age,
    @JsonProperty("affiche") @NotBlank String poster,
    @JsonProperty("duree") @NotNull Integer duration
) {
    // On créer une entité Film à partir des infos qu'on nous a
    // transmis dans la requete
    public Film toEntity(){
        Film film = new Film();
        film.setId(id);
        film.setTitle(title);
        film.setReleaseYear(releaseYear);
        film.setSynopsis(synopsis);
        film.setAge(age);
        film.setPoster(poster);
        film.setDuration(duration);
        return film;
    }
}