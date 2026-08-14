package com.it355.festival.controller;

import com.it355.festival.config.FestivalPodesavanja;
import com.it355.festival.service.PregledService;
import com.it355.festival.service.ZapisNijeNadjen;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;

/**
 * Prikazuje razumljivu stranicu kada traženi zapis ne postoji.
 *
 * <p>Bez ove obrade korisnik bi, na primer posle otvaranja adrese sa oznakom
 * obrisanog zapisa, video Spring-ovu podrazumevanu stranicu greške.</p>
 *
 * <p>Metode označene sa {@code @ModelAttribute} ne pozivaju se pri obradi izuzetaka,
 * pa se zajednički podaci za zaglavlje i meni ovde dodaju ručno.</p>
 */
@ControllerAdvice
public class ObradaGresaka {

    private final FestivalPodesavanja podesavanja;
    private final PregledService pregledService;

    public ObradaGresaka(FestivalPodesavanja podesavanja, PregledService pregledService) {
        this.podesavanja = podesavanja;
        this.pregledService = pregledService;
    }

    @ExceptionHandler(ZapisNijeNadjen.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView zapisNijeNadjen(ZapisNijeNadjen greska) {
        ModelAndView prikaz = new ModelAndView("greska");
        prikaz.addObject("festival", podesavanja);
        prikaz.addObject("statistika", pregledService.statistika());
        prikaz.addObject("objasnjenje", greska.getMessage());
        return prikaz;
    }
}
