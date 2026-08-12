package com.it355.festival.model;

/**
 * Nivo sponzorskog paketa. Redosled konstanti odgovara znacaju sponzora,
 * pa se po njemu sortira lista sponzora na pregledu.
 */
public enum NivoSponzorstva {

    GENERALNI("Generalni pokrovitelj"),
    ZLATNI("Zlatni"),
    SREBRNI("Srebrni"),
    BRONZANI("Bronzani");

    private final String naziv;

    NivoSponzorstva(String naziv) {
        this.naziv = naziv;
    }

    public String getNaziv() {
        return naziv;
    }
}
