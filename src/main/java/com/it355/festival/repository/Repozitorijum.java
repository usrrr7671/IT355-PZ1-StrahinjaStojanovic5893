package com.it355.festival.repository;

import java.util.List;
import java.util.Optional;

/**
 * Zajednički ugovor svih repozitorijuma u aplikaciji.
 *
 * @param <T> tip modela kojim repozitorijum upravlja
 */
public interface Repozitorijum<T> {

    /**
     * @return svi zapisi, sortirani po identifikatoru
     */
    List<T> nadjiSve();

    /**
     * @param id identifikator traženog zapisa
     * @return zapis ako postoji, u suprotnom prazan {@code Optional}
     */
    Optional<T> nadjiPoId(Long id);

    /**
     * Upisuje novi zapis ili menja postojeći.
     *
     * @param entitet zapis koji se čuva
     * @return sačuvani zapis, sa popunjenim identifikatorom
     */
    T sacuvaj(T entitet);

    /**
     * @param id identifikator zapisa koji se briše
     * @return {@code true} ako je zapis postojao i obrisan je
     */
    boolean obrisi(Long id);

    /**
     * @param id identifikator koji se proverava
     * @return {@code true} ako zapis sa datim identifikatorom postoji
     */
    boolean postoji(Long id);

    /**
     * @return ukupan broj zapisa
     */
    long prebroj();
}
