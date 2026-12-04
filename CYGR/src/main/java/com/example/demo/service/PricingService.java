package com.example.demo.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;

import org.springframework.stereotype.Service;

import com.example.demo.entity.Client;
import com.example.demo.entity.Screening;

@Service
public class PricingService {

    public static final BigDecimal DISCOUNT = new BigDecimal("0.30");
    public static final int REDUCED_RATE_MAX_AGE = 14;

    public boolean isEligibleForReducedRate(Client client){
        if (client.isStudent()) {
            return true;
        }
        if (client.getBirthDate() == null) {
            return false;
        }
        int age = Period.between(client.getBirthDate(), LocalDate.now()).getYears();
        return age < REDUCED_RATE_MAX_AGE;
    }

    public BigDecimal seatPrice(Screening screening, Client client){
        BigDecimal price = screening.getPrice();
        if (isEligibleForReducedRate(client)) {
            price = price.multiply(BigDecimal.ONE.subtract(DISCOUNT));
        }
        return price.setScale(2, RoundingMode.HALF_UP);
    }
}
