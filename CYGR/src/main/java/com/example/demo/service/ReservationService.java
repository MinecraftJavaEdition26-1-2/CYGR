package com.example.demo.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Client;
import com.example.demo.entity.Reservation;
import com.example.demo.entity.Screening;
import com.example.demo.entity.Status;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.repository.ClientRepository;
import com.example.demo.repository.ReservationRepository;
import com.example.demo.repository.ScreeningRepository;

@Service
public class ReservationService {

    public static final int CANCELLATION_DEADLINE_HOURS = 2;

    private final ReservationRepository reservationRepository;
    private final ScreeningRepository screeningRepository;
    private final ClientRepository clientRepository;
    private final LoyaltyCardService loyaltyCardService;
    private final ScreeningService screeningService;
    private final PricingService pricingService;

    public ReservationService(ReservationRepository reservationRepository, ScreeningRepository screeningRepository,
                              ClientRepository clientRepository, LoyaltyCardService loyaltyCardService,
                              ScreeningService screeningService, PricingService pricingService) {
        this.reservationRepository = reservationRepository;
        this.screeningRepository = screeningRepository;
        this.clientRepository = clientRepository;
        this.loyaltyCardService = loyaltyCardService;
        this.screeningService = screeningService;
        this.pricingService = pricingService;
    }


    //nb place restante pour cette sceance
    public int remainingSeats(Screening screening) {
        return screeningService.remainingSeats(screening);
    }

    @Transactional
    public Reservation reserve(Long clientId, Long screeningId, int seatCount) {
        Client client = clientRepository.findById(clientId).orElseThrow(() -> new BusinessRuleException("Client introuvable"));
        Screening screening = screeningRepository.findById(screeningId).orElseThrow(() -> new BusinessRuleException("Séance introuvable"));

        // Regle 1, au moins une place
        if (seatCount < 1) {
            throw new BusinessRuleException("Il faut réserver au moins une place");
        }

        // Regle 2, pas de surréservation
        int remaining = remainingSeats(screening);
        if (seatCount > remaining) {
            throw new BusinessRuleException("Il ne reste que " + remaining + " place(s)");
        }

        // Regle 3, age minimum du film
        int age = Period.between(client.getBirthDate(), LocalDate.now()).getYears();
        Integer minimumAge = screening.getFilm().getAge();
        if (minimumAge != null && age < minimumAge) {
            throw new BusinessRuleException("Film interdit aux moins de " + minimumAge + " ans");
        }

        // Fidélité
        boolean freeSeat = loyaltyCardService.applyLoyalty(client, seatCount);
        int paidSeats = freeSeat ? seatCount - 1 : seatCount;

        // Tout est bon, on enregistre.
        Reservation reservation = new Reservation();
        reservation.setClient(client);
        reservation.setScreening(screening);
        reservation.setSeatCount(seatCount);
        reservation.setFreeSeat(freeSeat);
        reservation.setTotalPrice(pricingService.seatPrice(screening, client).multiply(BigDecimal.valueOf(paidSeats)));
        reservation.setReservationDate(LocalDateTime.now());
        return reservationRepository.save(reservation);
    }

    @Transactional
    public Reservation cancel(Long clientId, Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new BusinessRuleException("Réservation introuvable"));

        // la réservation doit appartenir à ce client
        if (!reservation.getClient().getId().equals(clientId)) {
            throw new BusinessRuleException("Cette réservation n'appartient pas à ce client");
        }

        // Vérifie le statut
        if (reservation.getStatus() == Status.CANCELLED) {
            throw new BusinessRuleException("Cette réservation est déjà annulée");
        }

        // Vérifie l'heure avant la sceance
        LocalDateTime deadline = reservation.getScreening().getStartDateTime().minusHours(CANCELLATION_DEADLINE_HOURS);
        if (LocalDateTime.now().isAfter(deadline)) {
            throw new BusinessRuleException("Annulation impossible, la séance commence dans moins de " + CANCELLATION_DEADLINE_HOURS + " h");
        }

        // Fidélité : peut refuser l'annulation si les points ont déjà été dépensés
        loyaltyCardService.cancelLoyalty(reservation);

        // tout est bon.
        reservation.setStatus(Status.CANCELLED);
        return reservationRepository.save(reservation);
    }



    public List<Screening> upcomingScreenings() {
        LocalDateTime now = LocalDateTime.now();
        return screeningRepository.findAll().stream()
                .filter(s -> s.getStartDateTime().isAfter(now))
                .sorted(Comparator.comparing(Screening::getStartDateTime))
                .toList();
    }

    public List<Screening> upcomingScreenings(Long filmId, LocalDate date) {
        return upcomingScreenings().stream()
                .filter(s -> filmId == null || s.getFilm().getId().equals(filmId))
                .filter(s -> date == null || s.getStartDateTime().toLocalDate().equals(date))
                .toList();
    }



}
