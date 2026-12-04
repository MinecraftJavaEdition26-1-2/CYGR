package com.example.demo.dto;

import java.time.LocalDate;
import com.example.demo.entity.Client;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

//ce que le client HTTP envoie, pas de "id" et "isAdmin" pour pas se mettre admin via l'API
// @JsonProperty : les champs du JSON de l'API gardent leurs noms français
public record ClientRequest(
        @JsonProperty("nom") @NotBlank String lastName,
        @JsonProperty("prenom") @NotBlank String firstName,
        @NotBlank @Email String email,
        @JsonProperty("dateNaissance") @NotNull @Past LocalDate birthDate,
        @JsonProperty("etudiant") boolean student) {

    public Client toEntity() {
        Client client = new Client();
        client.setLastName(lastName);
        client.setFirstName(firstName);
        client.setEmail(email);
        client.setBirthDate(birthDate);
        client.setStudent(student);
        return client;
    }
}