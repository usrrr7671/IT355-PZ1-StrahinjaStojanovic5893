package com.it355.festival.controller;

import com.it355.festival.service.PoslovnaGreska;
import org.springframework.validation.BindingResult;

/**
 * Prenosi grešku iz servisnog sloja u rezultat provere forme.
 */
final class Greske {

    /** Šifra pod kojom se prijavljuju greške nastale u servisnom sloju. */
    private static final String SIFRA = "poslovnoPravilo";

    private Greske() {
    }

    /**
     * @param rezultat rezultat provere forme
     * @param greska greška koju je prijavio servis
     */
    static void upisi(BindingResult rezultat, PoslovnaGreska greska) {
        if (greska.imaPolje()) {
            rezultat.rejectValue(greska.getPolje(), SIFRA, greska.getMessage());
        } else {
            rezultat.reject(SIFRA, greska.getMessage());
        }
    }
}
