package com.example.demo.dto;

import java.time.LocalDate;
import com.example.demo.entity.LoyaltyCard;
import com.example.demo.entity.Client;
import com.fasterxml.jackson.annotation.JsonProperty;

//ce que l'API renvoie
// @JsonProperty : les champs du JSON de l'API gardent leurs noms français
public record ClientResponse(
        Long id,
        @JsonProperty("nom") String lastName,
        @JsonProperty("prenom") String firstName,
        String email,
        @JsonProperty("dateNaissance") LocalDate birthDate,
        @JsonProperty("etudiant") boolean student,
        @JsonProperty("numeroCarte") String cardNumber,          // null si pas de carte
        @JsonProperty("pointsFidelite") Integer loyaltyPoints,   // null si pas de carte
        @JsonProperty("nombreReservations") int reservationCount) {

    public static ClientResponse from(Client c) {
        LoyaltyCard card = c.getCard();
        return new ClientResponse(
                c.getId(), c.getLastName(), c.getFirstName(), c.getEmail(), c.getBirthDate(), c.isStudent(),
                card != null ? card.getNumber() : null,
                card != null ? card.getPoints() : null,
                c.getReservations().size());
    }
}