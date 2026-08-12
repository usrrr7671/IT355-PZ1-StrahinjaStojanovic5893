package com.it355.festival.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Sponzor festivala i paket podrške koji je ugovoren.
 */
public class Sponzor {

    private Long id;

    @NotBlank(message = "Naziv sponzora je obavezan.")
    @Size(max = 80, message = "Naziv sponzora može imati najviše 80 karaktera.")
    private String naziv;

    @NotNull(message = "Nivo sponzorstva je obavezan.")
    private NivoSponzorstva nivo;

    @NotNull(message = "Iznos podrške je obavezan.")
    @DecimalMin(value = "0.0", inclusive = false, message = "Iznos podrške mora biti veći od nule.")
    private BigDecimal iznosPodrske;

    @NotBlank(message = "Kontakt e-mail je obavezan.")
    @Email(message = "Unesite ispravnu e-mail adresu.")
    @Size(max = 120, message = "E-mail može imati najviše 120 karaktera.")
    private String kontaktEmail;

    @Size(max = 120, message = "Adresa sajta može imati najviše 120 karaktera.")
    private String sajt;

    public Sponzor() {
    }

    public Sponzor(Long id, String naziv, NivoSponzorstva nivo, BigDecimal iznosPodrske,
                   String kontaktEmail, String sajt) {
        this.id = id;
        this.naziv = naziv;
        this.nivo = nivo;
        this.iznosPodrske = iznosPodrske;
        this.kontaktEmail = kontaktEmail;
        this.sajt = sajt;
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

    public NivoSponzorstva getNivo() {
        return nivo;
    }

    public void setNivo(NivoSponzorstva nivo) {
        this.nivo = nivo;
    }

    public BigDecimal getIznosPodrske() {
        return iznosPodrske;
    }

    public void setIznosPodrske(BigDecimal iznosPodrske) {
        this.iznosPodrske = iznosPodrske;
    }

    public String getKontaktEmail() {
        return kontaktEmail;
    }

    public void setKontaktEmail(String kontaktEmail) {
        this.kontaktEmail = kontaktEmail;
    }

    public String getSajt() {
        return sajt;
    }

    public void setSajt(String sajt) {
        this.sajt = sajt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Sponzor sponzor)) {
            return false;
        }
        return Objects.equals(id, sponzor.id);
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
