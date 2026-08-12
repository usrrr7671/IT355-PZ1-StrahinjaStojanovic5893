package com.it355.festival.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Nastup je centralni model aplikacije — povezuje bend, binu i termin.
 *
 * <p>Veze ka bendu i bini čuvaju se preko identifikatora ({@code bendId}, {@code binaId}),
 * a ne preko ugnežđenih objekata. Time model ostaje jednostavan, a spajanje podataka
 * radi servisni sloj, koji jedini zna kako se do benda i bine dolazi.</p>
 *
 * <p>Provera da li se dva nastupa preklapaju u vremenu takođe je poslovno pravilo
 * i nalazi se u servisnom sloju; ovde postoji samo izvedeni podatak o kraju nastupa.</p>
 */
public class Nastup {

    private Long id;

    @NotNull(message = "Bend je obavezan.")
    private Long bendId;

    @NotNull(message = "Bina je obavezna.")
    private Long binaId;

    @NotNull(message = "Termin početka je obavezan.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime pocetak;

    @Min(value = 15, message = "Nastup mora trajati najmanje 15 minuta.")
    @Max(value = 300, message = "Nastup može trajati najviše 300 minuta.")
    private int trajanjeMinuta = 60;

    @Size(max = 200, message = "Napomena može imati najviše 200 karaktera.")
    private String napomena;

    public Nastup() {
    }

    public Nastup(Long id, Long bendId, Long binaId, LocalDateTime pocetak, int trajanjeMinuta, String napomena) {
        this.id = id;
        this.bendId = bendId;
        this.binaId = binaId;
        this.pocetak = pocetak;
        this.trajanjeMinuta = trajanjeMinuta;
        this.napomena = napomena;
    }

    /**
     * Vreme završetka nastupa, izvedeno iz početka i trajanja.
     *
     * @return trenutak kada se nastup završava, ili {@code null} ako početak nije postavljen
     */
    public LocalDateTime getKraj() {
        return pocetak == null ? null : pocetak.plusMinutes(trajanjeMinuta);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBendId() {
        return bendId;
    }

    public void setBendId(Long bendId) {
        this.bendId = bendId;
    }

    public Long getBinaId() {
        return binaId;
    }

    public void setBinaId(Long binaId) {
        this.binaId = binaId;
    }

    public LocalDateTime getPocetak() {
        return pocetak;
    }

    public void setPocetak(LocalDateTime pocetak) {
        this.pocetak = pocetak;
    }

    public int getTrajanjeMinuta() {
        return trajanjeMinuta;
    }

    public void setTrajanjeMinuta(int trajanjeMinuta) {
        this.trajanjeMinuta = trajanjeMinuta;
    }

    public String getNapomena() {
        return napomena;
    }

    public void setNapomena(String napomena) {
        this.napomena = napomena;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Nastup nastup)) {
            return false;
        }
        return Objects.equals(id, nastup.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
