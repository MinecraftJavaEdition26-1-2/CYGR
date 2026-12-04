package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.Reservation;


public interface ReservationRepository extends JpaRepository<Reservation,Long>{

    // somme des places réservées pour une séance
    @Query("SELECT COALESCE(SUM(r.seatCount), 0) FROM Reservation r " +
           "WHERE r.screening.id = :screeningId " +
           "AND r.status = com.example.demo.entity.Status.CONFIRMED")
    Long totalSeats(@Param("screeningId") Long screeningId);

}
