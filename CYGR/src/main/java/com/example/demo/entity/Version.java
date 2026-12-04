package com.example.demo.entity;

public enum Version {
    VF("VF"),
    VO("VOST");

    private final String label;

    Version(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
