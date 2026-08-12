package com.it355.festival.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Objects;

/**
 * Bina (pozornica) na kojoj se održavaju nastupi.
 */
public class Bina {

    private Long id;

    @NotBlank(message = "Naziv bine je obavezan.")
    @Size(max = 60, message = "Naziv bine može imati najviše 60 karaktera.")
    private String naziv;

    @NotBlank(message = "Lokacija je obavezna.")
    @Size(max = 80, message = "Lokacija može imati najviše 80 karaktera.")
    private String lokacija;

    @Min(value = 50, message = "Kapacitet mora biti najmanje 50.")
    @Max(value = 100000, message = "Kapacitet može biti najviše 100000.")
    private int kapacitet = 50;

    private boolean natkrivena;

    public Bina() {
    }

    public Bina(Long id, String naziv, String lokacija, int kapacitet, boolean natkrivena) {
        this.id = id;
        this.naziv = naziv;
        this.lokacija = lokacija;
        this.kapacitet = kapacitet;
        this.natkrivena = natkrivena;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNaziv() {
        return naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }

    public String getLokacija() {
        return lokacija;
    }

    public void setLokacija(String lokacija) {
        this.lokacija = lokacija;
    }

    public int getKapacitet() {
        return kapacitet;
    }

    public void setKapacitet(int kapacitet) {
        this.kapacitet = kapacitet;
    }

    public boolean isNatkrivena() {
        return natkrivena;
    }

    public void setNatkrivena(boolean natkrivena) {
        this.natkrivena = natkrivena;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Bina bina)) {
            return false;
        }
        return Objects.equals(id, bina.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return naziv;
    }
}
