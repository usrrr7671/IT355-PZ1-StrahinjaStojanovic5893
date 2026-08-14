package com.it355.festival.controller;

import com.it355.festival.config.FestivalPodesavanja;
import com.it355.festival.dto.StatistikaFestivala;
import com.it355.festival.service.PregledService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Dopunjuje model podacima koji su potrebni na svakoj stranici.
 */
@ControllerAdvice
public class GlobalniModel {

    private final FestivalPodesavanja podesavanja;
    private final PregledService pregledService;

    public GlobalniModel(FestivalPodesavanja podesavanja, PregledService pregledService) {
        this.podesavanja = podesavanja;
        this.pregledService = pregledService;
    }

    @ModelAttribute("festival")
    public FestivalPodesavanja festival() {
        return podesavanja;
    }

    @ModelAttribute("statistika")
    public StatistikaFestivala statistika() {
        return pregledService.statistika();
    }
}
