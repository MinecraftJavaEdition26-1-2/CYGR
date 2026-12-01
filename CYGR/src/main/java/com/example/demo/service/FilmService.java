package com.example.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Film;
import com.example.demo.exception.RegleMetierException;
import com.example.demo.exception.exception.RessourceIntrouvableException;
import com.example.demo.repository.ActeurRepository;
import com.example.demo.repository.FilmRepository;
import com.example.demo.repository.SeanceRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service 
public class FilmService {
    
    private final FilmRepository filmRepository;
    private final SeanceRepository seanceRepository;
    private final ActeurRepository acteurRepository;

    public FilmService(FilmRepository filmRepository, SeanceRepository seanceRepository, ActeurRepository acteurRepository){
        this.filmRepository = filmRepository;
        this.seanceRepository = seanceRepository;
        this.acteurRepository = acteurRepository;
    }

    public List<Film> findAll(){
        return filmRepository.findAll();
    }

    public Film modifier(Long id, Film nouveau) {
        Film existant = findById(id);          // RessourceIntrouvableException si l'id n'existe pas
        existant.setNom(nouveau.getNom());
        existant.setAnneeSortie(nouveau.getAnneeSortie());
        existant.setDuree(nouveau.getDuree());
        existant.setSynopsis(nouveau.getSynopsis());
        existant.setAge(nouveau.getAge());
        existant.setAffiche(nouveau.getAffiche());
        return filmRepository.save(existant); 
    }

    // Formulaire de modification : met à jour les infos du film et remplace sa liste
    // d'acteurs par ceux cochés (idActeurs vaut null si aucune case n'est cochée).
    @Transactional
    public Film modifier(Long id, Film nouveau, List<Long> idActeurs) {
        Film film = modifier(id, nouveau);
        film.getActeurs().clear();
        if (idActeurs != null) {
            film.getActeurs().addAll(acteurRepository.findAllById(idActeurs));
        }
        return filmRepository.save(film);
    }

    public void enregistrer(Film film){
        filmRepository.save(film);
    }

    public void supprimer(Film film){
        filmRepository.delete(film);
    }

    public void deleteById(long id){
        Film film = findById(id); // lève une RessourceIntrouvableException si l'id n'existe pas

        // on ne supprime pas un film qui a des séances (clé étrangère film_id dans seance)
        if (seanceRepository.existsByFilmId(id)) {
            throw new RegleMetierException("Impossible de supprimer " + film.getNom() + " : ce film a des séances programmées");
        }

        filmRepository.delete(film);
    }

    public Film findById(long id){
        return filmRepository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Film introuvable (id " + id + ")"));
    }

    public List<Film> rechercherParNom(String nom){
        if (nom == null || nom.isBlank()) {
            return filmRepository.findAll();
        }
        return filmRepository.findByNomContainingIgnoreCase(nom);
    }

    public List<Film> findFilmsALAffiche(){
        LocalDateTime maintenant = LocalDateTime.now();
        return seanceRepository.findByDateHeureDebutBetween(maintenant, maintenant.plusDays(7)) // Récupère les séances de la semaine à venir
                .stream() // transforme le tout en stream pour pouvoir les manipuler plus facilement
                .map(seance -> seance.getFilm()) // récupère le film de chaque séance
                .distinct() // supprime les doublons
                .toList(); // transforme le tout en liste
    }

}
