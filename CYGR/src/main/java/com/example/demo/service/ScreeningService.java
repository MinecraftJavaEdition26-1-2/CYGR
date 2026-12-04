package com.example.demo.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import com.example.demo.entity.Film;
import com.example.demo.entity.Room;
import com.example.demo.entity.Screening;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.repository.FilmRepository;
import com.example.demo.repository.ReservationRepository;
import com.example.demo.repository.RoomRepository;
import com.example.demo.repository.ScreeningRepository;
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
public class ScreeningService {

    public static final int CLEANING_MINUTES = 15;

    private final ScreeningRepository screeningRepository;
    private final FilmRepository filmRepository;
    private final RoomRepository roomRepository;
    private final ReservationRepository reservationRepository;

    public ScreeningService(ScreeningRepository screeningRepository, FilmRepository filmRepository, RoomRepository roomRepository,
                            ReservationRepository reservationRepository){
        this.screeningRepository = screeningRepository;
        this.filmRepository = filmRepository;
        this.roomRepository = roomRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<Screening> findAll(){
        return screeningRepository.findAllByOrderByStartDateTimeAsc();
    }

    public List<Screening> findByRoom(Long roomId){
        return screeningRepository.findByRoomIdOrderByStartDateTimeAsc(roomId);
    }

    public List<Screening> findByFilm(Long filmId){
        return screeningRepository.findByFilmIdOrderByStartDateTimeAsc(filmId);
    }

    public List<Screening> search(Long roomId, Long filmId){
        if (roomId != null && filmId != null) {
            return screeningRepository.findByRoomIdAndFilmIdOrderByStartDateTimeAsc(roomId, filmId);
        }
        if (roomId != null) {
            return findByRoom(roomId);
        }
        if (filmId != null) {
            return findByFilm(filmId);
        }
        return findAll();
    }

    public Optional<Screening> findById(Long id){
        return screeningRepository.findById(id);
    }

    public Map<Room, List<Screening>> getSchedule(LocalDateTime start, LocalDateTime end){
        List<Screening> screenings = new ArrayList<>(screeningRepository.findByStartDateTimeBetween(start, end));
        screenings.sort(Comparator.comparing(Screening::getStartDateTime));

        Map<Room, List<Screening>> schedule = new LinkedHashMap<>();
        for (Room room : roomRepository.findAll(Sort.by("name"))) {
            List<Screening> roomScreenings = new ArrayList<>();
            for (Screening screening : screenings) {
                if (screening.getRoom().getId().equals(room.getId())) {
                    roomScreenings.add(screening);
                }
            }
            schedule.put(room, roomScreenings);
        }
        return schedule;
    }

    public int remainingSeats(Screening screening){
        Long reservedSeats = reservationRepository.totalSeats(screening.getId());
        return screening.getRoom().getCapacity() - reservedSeats.intValue();
    }

    public Map<Long, Integer> remainingSeatsByScreening(List<Screening> screenings){
        Map<Long, Integer> seats = new HashMap<>();
        for (Screening screening : screenings) {
            seats.put(screening.getId(), remainingSeats(screening));
        }
        return seats;
    }

    public Screening save(Screening screening){
        return screeningRepository.save(screening);
    }

    public Screening save(Screening screening, Long filmId, Long roomId){
        if (screening.getStartDateTime().isBefore(LocalDateTime.now())) {
            throw new BusinessRuleException("Impossible de programmer une séance dans le passé");
        }

        Film film = filmRepository.findById(filmId)
            .orElseThrow(() -> new BusinessRuleException("Film introuvable"));
        Room room = roomRepository.findById(roomId)
            .orElseThrow(() -> new BusinessRuleException("Salle introuvable"));

        if (screening.getId() != null) {
            Long reservedSeats = reservationRepository.totalSeats(screening.getId());
            if (reservedSeats > room.getCapacity()) {
                throw new BusinessRuleException("Impossible de placer la séance dans " + room.getName()
                        + " : " + reservedSeats + " places sont déjà réservées pour seulement "
                        + room.getCapacity() + " places dans la salle");
            }
        }

        LocalDateTime start = screening.getStartDateTime();
        LocalDateTime end = computeEnd(start, film);

        for (Screening other : screeningRepository.findByRoomIdOrderByStartDateTimeAsc(room.getId())) {
            if (other.getId().equals(screening.getId())) {
                continue;
            }
            LocalDateTime otherStart = other.getStartDateTime();
            LocalDateTime otherEnd = computeEnd(otherStart, other.getFilm());

            if (start.isBefore(otherEnd) && otherStart.isBefore(end)) {
                DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm");
                throw new BusinessRuleException(room.getName() + " est déjà occupée par la séance de "
                        + other.getFilm().getTitle() + " du " + otherStart.format(format)
                        + " (salle libre à " + otherEnd.format(DateTimeFormatter.ofPattern("HH:mm"))
                        + ", nettoyage compris)");
            }
        }

        screening.setFilm(film);
        screening.setRoom(room);
        return screeningRepository.save(screening);
    }

    private LocalDateTime computeEnd(LocalDateTime start, Film film){
        if (film.getDuration() == null) {
            throw new BusinessRuleException("La durée du film " + film.getTitle()
                    + " n'est pas renseignée : impossible de vérifier les chevauchements");
        }
        return start.plusMinutes(film.getDuration() + CLEANING_MINUTES);
    }

    public void delete(Long id){
        Screening screening = screeningRepository.findById(id)
            .orElseThrow(() -> new BusinessRuleException("Séance introuvable"));

        if (!screening.getReservations().isEmpty()) {
            throw new BusinessRuleException("Impossible de supprimer la séance de " + screening.getFilm().getTitle()
                    + " du " + screening.getStartDateTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm"))
                    + " : elle a " + screening.getReservations().size() + " réservation(s)");
        }

        screeningRepository.delete(screening);
    }
}
