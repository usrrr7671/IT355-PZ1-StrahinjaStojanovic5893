package com.it355.festival.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Podešavanja festivala učitana iz {@code application.properties}.
 *
 * <p>Naziv festivala i datumi njegovog trajanja nisu podaci koje korisnik menja
 * kroz aplikaciju, pa se drže u konfiguraciji, a ne u modelu.</p>
 */
@Component
@ConfigurationProperties(prefix = "festival")
public class FestivalPodesavanja {

    private String naziv;
    private LocalDate pocetak;
    private LocalDate kraj;

    public String getNaziv() {
        return naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }

    public LocalDate getPocetak() {
        return pocetak;
    }

    public void setPocetak(LocalDate pocetak) {
        this.pocetak = pocetak;
    }

    public LocalDate getKraj() {
        return kraj;
    }

    public void setKraj(LocalDate kraj) {
        this.kraj = kraj;
    }

    /**
     * @param datum datum koji se proverava
     * @return {@code true} ako datum pada u okviru trajanja festivala
     */
    public boolean uOkviruFestivala(LocalDate datum) {
        return datum != null && !datum.isBefore(pocetak) && !datum.isAfter(kraj);
    }
}
