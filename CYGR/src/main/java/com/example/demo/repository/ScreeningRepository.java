
package com.example.demo.repository;

import com.example.demo.entity.Screening;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ScreeningRepository extends JpaRepository<Screening, Long> {
    List<Screening> findAllByOrderByStartDateTimeAsc();

    List<Screening> findByRoomIdOrderByStartDateTimeAsc(Long roomId);

    List<Screening> findByFilmIdOrderByStartDateTimeAsc(Long filmId);

    List<Screening> findByRoomIdAndFilmIdOrderByStartDateTimeAsc(Long roomId, Long filmId);

    // Fonction qui permet de récupérer toutes les séances dont la date de début est comprise entre les deux dates passées en paramètre
    List<Screening> findByStartDateTimeBetween(LocalDateTime start, LocalDateTime end);

    // true si au moins une séance utilise ce film
    boolean existsByFilmId(Long filmId);

}
