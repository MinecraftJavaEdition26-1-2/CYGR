package com.example.demo.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.LoyaltyCard;
import com.example.demo.entity.Client;
import com.example.demo.entity.Reservation;
import com.example.demo.entity.Status;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.repository.LoyaltyCardRepository;
import com.example.demo.repository.ClientRepository;

@Service
public class LoyaltyCardService {

    private final LoyaltyCardRepository loyaltyCardRepository;
    private final ClientRepository clientRepository;
    public static final int POINTS_PER_SEAT = 10;
    public static final int FREE_SEAT_THRESHOLD = 100;


    public LoyaltyCardService(LoyaltyCardRepository loyaltyCardRepository, ClientRepository clientRepository){
        this.loyaltyCardRepository = loyaltyCardRepository;
        this.clientRepository = clientRepository;
    }

    public List<LoyaltyCard> findAll(){
        return loyaltyCardRepository.findAll();
    }

    // Au démarrage : donne une carte aux clients créés avant la création automatique
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void createMissingCards() {
        for (Client client : clientRepository.findByCardIsNull()) {
            createCard(client);
        }
    }

    // Le client doit déjà être enregistré : son id sert à former le numéro de la carte
    @Transactional
    public Client createCard(Client client) {
        // Règle : une seule carte par client (relation 1-1)
        if (client.getCard() != null) {
            throw new BusinessRuleException("Ce client a déjà une carte de fidélité");
        }

        LoyaltyCard card = new LoyaltyCard();
        card.setNumber(String.format("CF-%06d", client.getId())); // ex : CF-000003
        card.setPoints(pointsAlreadyEarned(client));
        card.setCreationDate(LocalDate.now());

        // On relie les deux côtés de la relation
        client.setCard(card);
        card.setClient(client);

        return clientRepository.save(client); // la carte est enregistrée avec (cascade ALL)
    }

    // 0 pour un nouveau client. Pour un ancien client, on compte ses réservations confirmées :
    // sans ces points, cancelLoyalty() refuserait de les annuler
    private int pointsAlreadyEarned(Client client) {
        int points = 0;
        for (Reservation reservation : client.getReservations()) {
            if (reservation.getStatus() == Status.CONFIRMED) {
                points += reservation.getSeatCount() * POINTS_PER_SEAT;
            }
        }
        return points;
    }



    //retourne true si une place est offerte, 10 points par place reserver et a 100 points une place offerte.
    @Transactional
    public boolean applyLoyalty(Client client, int seatCount) {
        LoyaltyCard card = client.getCard();

        // Pas de carte : pas de points, pas de place offerte
        if (card == null) {
            return false;
        }

        // 1) Place offerte si le seuil est atteint (avec les points d'AVANT cette réservation)
        boolean freeSeat = card.getPoints() >= FREE_SEAT_THRESHOLD;
        if (freeSeat) {
            card.setPoints(card.getPoints() - FREE_SEAT_THRESHOLD);
        }

        // 2) Points crédités sur les places payées uniquement
        int paidSeats = freeSeat ? seatCount - 1 : seatCount;
        card.setPoints(card.getPoints() + paidSeats * POINTS_PER_SEAT);

        loyaltyCardRepository.save(card);
        return freeSeat;
    }


    //retire une réservation ainsi que les points de fideliter qui était associé.
    @Transactional
    public void cancelLoyalty(Reservation reservation) {
        LoyaltyCard card = reservation.getClient().getCard();
        if (card == null) {
            return;
        }

        boolean freeSeat = Boolean.TRUE.equals(reservation.getFreeSeat());
        int paidSeats = freeSeat ? reservation.getSeatCount() - 1 : reservation.getSeatCount();

        int points = card.getPoints() - paidSeats * POINTS_PER_SEAT;
        if (freeSeat) {
            points += FREE_SEAT_THRESHOLD;
        }

        // Les points de cette réservation ont déjà été dépensés pour une place offerte
        if (points < 0) {
            throw new BusinessRuleException("Annulation impossible : les points de cette réservation ont servi "
                    + "à obtenir une place offerte. Annulez d'abord la réservation avec la place offerte.");
        }

        card.setPoints(points);
        loyaltyCardRepository.save(card);
    }


}
