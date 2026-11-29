package com.example.demo.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import com.example.demo.entity.Film;
import com.example.demo.entity.Salle;
import com.example.demo.entity.Seance;
import com.example.demo.exception.RegleMetierException;
import com.example.demo.repository.FilmRepository;
import com.example.demo.repository.ReservationRepository;
import com.example.demo.repository.SalleRepository;
import com.example.demo.repository.SeanceRepository;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class SeanceService {

    public static final int NETTOYAGE_MINUTES = 15;

    private final SeanceRepository seanceRepository;
    private final FilmRepository filmRepository;
    private final SalleRepository salleRepository;
    private final ReservationRepository reservationRepository;

    public SeanceService(SeanceRepository seanceRepository, FilmRepository filmRepository, SalleRepository salleRepository,
                         ReservationRepository reservationRepository){
        this.seanceRepository = seanceRepository;
        this.filmRepository = filmRepository;
        this.salleRepository = salleRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<Seance> findAll(){
        return seanceRepository.findAllByOrderByDateHeureDebutAsc();
    }

    public List<Seance> findBySalle(Long salleId){
        return seanceRepository.findBySalleIdOrderByDateHeureDebutAsc(salleId);
    }

    public List<Seance> findByFilm(Long filmId){
        return seanceRepository.findByFilmIdOrderByDateHeureDebutAsc(filmId);
    }

    public List<Seance> rechercher(Long salleId, Long filmId){
        if (salleId != null && filmId != null) {
            return seanceRepository.findBySalleIdAndFilmIdOrderByDateHeureDebutAsc(salleId, filmId);
        }
        if (salleId != null) {
            return findBySalle(salleId);
        }
        if (filmId != null) {
            return findByFilm(filmId);
        }
        return findAll();
    }

    public Optional<Seance> findById(Long id){
        return seanceRepository.findById(id);
    }

    public Map<Salle, List<Seance>> planning(LocalDateTime debut, LocalDateTime fin){
        List<Seance> seances = new ArrayList<>(seanceRepository.findByDateHeureDebutBetween(debut, fin));
        seances.sort(Comparator.comparing(Seance::getDateHeureDebut));

        Map<Salle, List<Seance>> planning = new LinkedHashMap<>();
        for (Salle salle : salleRepository.findAll(Sort.by("nom"))) {
            List<Seance> seancesDeLaSalle = new ArrayList<>();
            for (Seance seance : seances) {
                if (seance.getSalle().getId().equals(salle.getId())) {
                    seancesDeLaSalle.add(seance);
                }
            }
            planning.put(salle, seancesDeLaSalle);
        }
        return planning;
    }

    public int placesRestantes(Seance seance){
        Long placesReservees = reservationRepository.totalPlaces(seance.getId());
        return seance.getSalle().getCapacite() - placesReservees.intValue();
    }

    public Map<Long, Integer> placesRestantesParSeance(List<Seance> seances){
        Map<Long, Integer> places = new HashMap<>();
        for (Seance seance : seances) {
            places.put(seance.getId(), placesRestantes(seance));
        }
        return places;
    }

    public Seance save(Seance seance){
        return seanceRepository.save(seance);
    }

    public Seance enregistrer(Seance seance, Long filmId, Long salleId){
        if (seance.getDateHeureDebut().isBefore(LocalDateTime.now())) {
            throw new RegleMetierException("Impossible de programmer une séance dans le passé");
        }

        Film film = filmRepository.findById(filmId)
            .orElseThrow(() -> new RegleMetierException("Film introuvable"));
        Salle salle = salleRepository.findById(salleId)
            .orElseThrow(() -> new RegleMetierException("Salle introuvable"));

        if (seance.getId() != null) {
            Long placesReservees = reservationRepository.totalPlaces(seance.getId());
            if (placesReservees > salle.getCapacite()) {
                throw new RegleMetierException("Impossible de placer la séance dans " + salle.getNom()
                        + " : " + placesReservees + " places sont déjà réservées pour seulement "
                        + salle.getCapacite() + " places dans la salle");
            }
        }

        LocalDateTime debut = seance.getDateHeureDebut();
        LocalDateTime fin = calculerFin(debut, film);

        for (Seance autre : seanceRepository.findBySalleIdOrderByDateHeureDebutAsc(salle.getId())) {
            if (autre.getId().equals(seance.getId())) {
                continue;
            }
            LocalDateTime debutAutre = autre.getDateHeureDebut();
            LocalDateTime finAutre = calculerFin(debutAutre, autre.getFilm());

            if (debut.isBefore(finAutre) && debutAutre.isBefore(fin)) {
                DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm");
                throw new RegleMetierException(salle.getNom() + " est déjà occupée par la séance de "
                        + autre.getFilm().getNom() + " du " + debutAutre.format(format)
                        + " (salle libre à " + finAutre.format(DateTimeFormatter.ofPattern("HH:mm"))
                        + ", nettoyage compris)");
            }
        }

        seance.setFilm(film);
        seance.setSalle(salle);
        return seanceRepository.save(seance);
    }

    private LocalDateTime calculerFin(LocalDateTime debut, Film film){
        if (film.getDuree() == null) {
            throw new RegleMetierException("La durée du film " + film.getNom()
                    + " n'est pas renseignée : impossible de vérifier les chevauchements");
        }
        return debut.plusMinutes(film.getDuree() + NETTOYAGE_MINUTES);
    }

    public void supprimer(Long id){
        Seance seance = seanceRepository.findById(id)
            .orElseThrow(() -> new RegleMetierException("Séance introuvable"));

        if (!seance.getReservations().isEmpty()) {
            throw new RegleMetierException("Impossible de supprimer la séance de " + seance.getFilm().getNom()
                    + " du " + seance.getDateHeureDebut().format(DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm"))
                    + " : elle a " + seance.getReservations().size() + " réservation(s)");
        }

        seanceRepository.delete(seance);
    }
}
