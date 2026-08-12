package com.it355.festival.repository;

import com.it355.festival.model.Bina;
import org.springframework.stereotype.Repository;
import org.springframework.web.context.annotation.ApplicationScope;

import java.util.Optional;

/**
 * Application scope skladište bina.
 */
@Repository
@ApplicationScope
public class BinaRepozitorijum extends ApstraktniMemorijskiRepozitorijum<Bina> {

    @Override
    protected Long procitajId(Bina bina) {
        return bina.getId();
    }

    @Override
    protected void postaviId(Bina bina, Long id) {
        bina.setId(id);
    }

    /**
     * Traži binu po nazivu, bez obzira na velika i mala slova.
     *
     * @param naziv naziv bine
     * @return bina ako postoji
     */
    public Optional<Bina> nadjiPoNazivu(String naziv) {
        if (naziv == null) {
            return Optional.empty();
        }
        return sviZapisi().stream()
                .filter(bina -> naziv.trim().equalsIgnoreCase(bina.getNaziv()))
                .findFirst();
    }
}
