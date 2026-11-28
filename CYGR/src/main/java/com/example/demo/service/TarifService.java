package com.example.demo.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;

import org.springframework.stereotype.Service;

import com.example.demo.entity.Client;
import com.example.demo.entity.Seance;

@Service
public class TarifService {

    public static final BigDecimal REDUCTION = new BigDecimal("0.30");
    public static final int AGE_MAXIMUM_TARIF_REDUIT = 14;

    public boolean aDroitAuTarifReduit(Client client){
        if (client.isEtudiant()) {
            return true;
        }
        if (client.getDateNaissance() == null) {
            return false;
        }
        int age = Period.between(client.getDateNaissance(), LocalDate.now()).getYears();
        return age < AGE_MAXIMUM_TARIF_REDUIT;
    }

    public BigDecimal prixPlace(Seance seance, Client client){
        BigDecimal prix = seance.getPrix();
        if (aDroitAuTarifReduit(client)) {
            prix = prix.multiply(BigDecimal.ONE.subtract(REDUCTION));
        }
        return prix.setScale(2, RoundingMode.HALF_UP);
    }
}
