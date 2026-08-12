package com.it355.festival.model;

import java.math.BigDecimal;

/**
 * Tip ulaznice za festival. Svaki tip nosi svoju preporucenu cenu,
 * koja se u formi za prodaju nudi kao podrazumevana vrednost.
 */
public enum TipKarte {

    DNEVNA("Dnevna", new BigDecimal("2500")),
    VIKEND("Vikend", new BigDecimal("5500")),
    VIP("VIP", new BigDecimal("12000"));

    private final String naziv;
    private final BigDecimal preporucenaCena;

    TipKarte(String naziv, BigDecimal preporucenaCena) {
        this.naziv = naziv;
        this.preporucenaCena = preporucenaCena;
    }

    public String getNaziv() {
        return naziv;
    }

    public BigDecimal getPreporucenaCena() {
        return preporucenaCena;
    }
}
