package com.it355.festival.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Prodata ulaznica za festival.
 *
 * <p>Serijski broj se ne unosi ručno — generiše ga servisni sloj prilikom prodaje,
 * na osnovu tipa karte i rednog broja.</p>
 */
public class Karta {

    private Long id;

    private String serijskiBroj;

    @NotNull(message = "Tip karte je obavezan.")
    private TipKarte tip;

    @NotNull(message = "Cena je obavezna.")
    @DecimalMin(value = "0.0", inclusive = false, message = "Cena mora biti veća od nule.")
    @DecimalMax(value = "100000.0", message = "Cena može biti najviše 100000 RSD.")
    private BigDecimal cena;

    @NotBlank(message = "Ime kupca je obavezno.")
    @Size(max = 80, message = "Ime kupca može imati najviše 80 karaktera.")
    private String imeKupca;

    @NotBlank(message = "E-mail kupca je obavezan.")
    @Email(message = "Unesite ispravnu e-mail adresu.")
    @Size(max = 120, message = "E-mail može imati najviše 120 karaktera.")
    private String email;

    @NotNull(message = "Datum prodaje je obavezan.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate datumProdaje = LocalDate.now();

    public Karta() {
    }

    public Karta(Long id, String serijskiBroj, TipKarte tip, BigDecimal cena,
                 String imeKupca, String email, LocalDate datumProdaje) {
        this.id = id;
        this.serijskiBroj = serijskiBroj;
        this.tip = tip;
        this.cena = cena;
        this.imeKupca = imeKupca;
        this.email = email;
        this.datumProdaje = datumProdaje;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSerijskiBroj() {
        return serijskiBroj;
    }

    public void setSerijskiBroj(String serijskiBroj) {
        this.serijskiBroj = serijskiBroj;
    }

    public TipKarte getTip() {
        return tip;
    }

    public void setTip(TipKarte tip) {
        this.tip = tip;
    }

    public BigDecimal getCena() {
        return cena;
    }

    public void setCena(BigDecimal cena) {
        this.cena = cena;
    }

    public String getImeKupca() {
        return imeKupca;
    }

    public void setImeKupca(String imeKupca) {
        this.imeKupca = imeKupca;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getDatumProdaje() {
        return datumProdaje;
    }

    public void setDatumProdaje(LocalDate datumProdaje) {
        this.datumProdaje = datumProdaje;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Karta karta)) {
            return false;
        }
        return Objects.equals(id, karta.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return serijskiBroj;
    }
}
