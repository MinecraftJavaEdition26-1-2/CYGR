package com.example.demo.entity;

public enum Version {
    VF("VF"),
    VO("VOST");

    private final String libelle;

    Version(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
