package com.example.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Film;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.exception.exception.ResourceNotFoundException;
import com.example.demo.repository.ActorRepository;
import com.example.demo.repository.FilmRepository;
import com.example.demo.repository.ScreeningRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FilmService {

    private final FilmRepository filmRepository;
    private final ScreeningRepository screeningRepository;
    private final ActorRepository actorRepository;

    public FilmService(FilmRepository filmRepository, ScreeningRepository screeningRepository, ActorRepository actorRepository){
        this.filmRepository = filmRepository;
        this.screeningRepository = screeningRepository;
        this.actorRepository = actorRepository;
    }

    public List<Film> findAll(){
        return filmRepository.findAll();
    }

    // Fonction update qui ne touche pas aux acteurs
    public Film update(Long id, Film updated) {
        // On remplacer chaque champs de l'ancienne version par ceux de la nouvelle
        // version comme ça on n'a pas besoin de recréer un Film en base et de supprimer l'ancien
        Film existing = findById(id);          // ResourceNotFoundException si l'id n'existe pas
        existing.setTitle(updated.getTitle());
        existing.setReleaseYear(updated.getReleaseYear());
        existing.setDuration(updated.getDuration());
        existing.setSynopsis(updated.getSynopsis());
        existing.setAge(updated.getAge());
        existing.setPoster(updated.getPoster());
        return filmRepository.save(existing);
    }

    // Fonction update qui met à jours les infos du film mais aussi sa liste d'acteurs
    // Transactional sert à faire en sorte que soit toutes les modifs de la fonction sont appliqué soit aucune n'est fait (au cas ou une echoue)
    @Transactional
    public Film update(Long id, Film updated, List<Long> actorIds) {
        // On appel l'autre fonction update pour les infos basique du Film
        Film film = update(id, updated);
        // On met à jours les nouveaux acteurs
        film.getActors().clear();
        if (actorIds != null) {
            film.getActors().addAll(actorRepository.findAllById(actorIds));
        }
        return filmRepository.save(film);
    }

    public void save(Film film){
        filmRepository.save(film);
    }

    public void delete(Film film){
        filmRepository.delete(film);
    }

    public void deleteById(long id){
        Film film = findById(id); // lève une ResourceNotFoundException si l'id n'existe pas

        // on ne supprime pas un film qui a des séances (à cause des problème de clé étrangère)
        if (screeningRepository.existsByFilmId(id)) {
            throw new BusinessRuleException("Impossible de supprimer " + film.getTitle() + " : ce film a des séances programmées");
        }

        filmRepository.delete(film);
    }

    public Film findById(long id){
        return filmRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Film introuvable (id " + id + ")"));
    }

    public List<Film> searchByTitle(String title){
        if (title == null || title.isBlank()) {
            return filmRepository.findAll();
        }
        return filmRepository.findByTitleContainingIgnoreCase(title);
    }

    public List<Film> findNowShowingFilms(){
        LocalDateTime now = LocalDateTime.now();
        return screeningRepository.findByStartDateTimeBetween(now, now.plusDays(7)) // Récupère les séances de la semaine à venir
                .stream() // transforme le tout en stream pour pouvoir les manipuler plus facilement
                .map(screening -> screening.getFilm()) // récupère le film de chaque séance
                .distinct() // supprime les doublons
                .toList(); // transforme le tout en liste
    }

}
