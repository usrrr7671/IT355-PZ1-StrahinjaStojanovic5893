package com.it355.festival.model;

/**
 * Muzički žanr kojim se bend bavi.
 */
public enum Zanr {

    ROK("Rok"),
    POP("Pop"),
    METAL("Metal"),
    HIP_HOP("Hip-hop"),
    ELEKTRONSKA("Elektronska"),
    DZEZ("Džez"),
    NARODNA("Narodna");

    private final String naziv;

    Zanr(String naziv) {
        this.naziv = naziv;
    }

    public String getNaziv() {
        return naziv;
    }
}
