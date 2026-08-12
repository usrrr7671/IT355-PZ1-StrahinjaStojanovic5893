package com.it355.festival.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Objects;

/**
 * Bend koji nastupa na festivalu.
 *
 * <p>Model sadrži samo podatke i pravila validacije pojedinačnih polja.
 * Poslovna pravila (npr. da naziv benda mora biti jedinstven) nalaze se
 * u servisnom sloju, čime se sloj modela drži odvojenim od logike.</p>
 */
public class Bend {

    private Long id;

    @NotBlank(message = "Naziv benda je obavezan.")
    @Size(max = 60, message = "Naziv benda može imati najviše 60 karaktera.")
    private String naziv;

    @NotNull(message = "Žanr je obavezan.")
    private Zanr zanr;

    @NotBlank(message = "Zemlja porekla je obavezna.")
    @Size(max = 40, message = "Zemlja porekla može imati najviše 40 karaktera.")
    private String zemljaPorekla;

    @Min(value = 1, message = "Bend mora imati bar jednog člana.")
    @Max(value = 30, message = "Bend može imati najviše 30 članova.")
    private int brojClanova = 1;

    @Size(max = 500, message = "Opis može imati najviše 500 karaktera.")
    private String opis;

    public Bend() {
    }

    public Bend(Long id, String naziv, Zanr zanr, String zemljaPorekla, int brojClanova, String opis) {
        this.id = id;
        this.naziv = naziv;
        this.zanr = zanr;
        this.zemljaPorekla = zemljaPorekla;
        this.brojClanova = brojClanova;
        this.opis = opis;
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

    public Zanr getZanr() {
        return zanr;
    }

    public void setZanr(Zanr zanr) {
        this.zanr = zanr;
    }

    public String getZemljaPorekla() {
        return zemljaPorekla;
    }

    public void setZemljaPorekla(String zemljaPorekla) {
        this.zemljaPorekla = zemljaPorekla;
    }

    public int getBrojClanova() {
        return brojClanova;
    }

    public void setBrojClanova(int brojClanova) {
        this.brojClanova = brojClanova;
    }

    public String getOpis() {
        return opis;
    }

    public void setOpis(String opis) {
        this.opis = opis;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Bend bend)) {
            return false;
        }
        return Objects.equals(id, bend.id);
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
