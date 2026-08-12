package com.it355.festival.repository;

import com.it355.festival.model.Bend;
import com.it355.festival.model.Zanr;
import org.springframework.stereotype.Repository;
import org.springframework.web.context.annotation.ApplicationScope;

import java.util.List;
import java.util.Optional;

/**
 * Application scope skladište bendova.
 */
@Repository
@ApplicationScope
public class BendRepozitorijum extends ApstraktniMemorijskiRepozitorijum<Bend> {

    @Override
    protected Long procitajId(Bend bend) {
        return bend.getId();
    }

    @Override
    protected void postaviId(Bend bend, Long id) {
        bend.setId(id);
    }

    /**
     * Traži bend po nazivu, bez obzira na velika i mala slova.
     *
     * @param naziv naziv benda
     * @return bend ako postoji
     */
    public Optional<Bend> nadjiPoNazivu(String naziv) {
        if (naziv == null) {
            return Optional.empty();
        }
        return sviZapisi().stream()
                .filter(bend -> naziv.trim().equalsIgnoreCase(bend.getNaziv()))
                .findFirst();
    }

    /**
     * @param zanr traženi žanr
     * @return svi bendovi datog žanra
     */
    public List<Bend> nadjiPoZanru(Zanr zanr) {
        return nadjiSve().stream()
                .filter(bend -> bend.getZanr() == zanr)
                .toList();
    }
}
