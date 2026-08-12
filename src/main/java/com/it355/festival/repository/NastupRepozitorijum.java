package com.it355.festival.repository;

import com.it355.festival.model.Nastup;
import org.springframework.stereotype.Repository;
import org.springframework.web.context.annotation.ApplicationScope;

import java.util.Comparator;
import java.util.List;

/**
 * Application scope skladište nastupa.
 */
@Repository
@ApplicationScope
public class NastupRepozitorijum extends ApstraktniMemorijskiRepozitorijum<Nastup> {

    @Override
    protected Long procitajId(Nastup nastup) {
        return nastup.getId();
    }

    @Override
    protected void postaviId(Nastup nastup, Long id) {
        nastup.setId(id);
    }

    /**
     * @param binaId identifikator bine
     * @return nastupi na datoj bini, hronološki poređani
     */
    public List<Nastup> nadjiPoBini(Long binaId) {
        return sviZapisi().stream()
                .filter(nastup -> nastup.getBinaId() != null && nastup.getBinaId().equals(binaId))
                .sorted(Comparator.comparing(Nastup::getPocetak))
                .toList();
    }

    /**
     * @param bendId identifikator benda
     * @return nastupi datog benda, hronološki poređani
     */
    public List<Nastup> nadjiPoBendu(Long bendId) {
        return sviZapisi().stream()
                .filter(nastup -> nastup.getBendId() != null && nastup.getBendId().equals(bendId))
                .sorted(Comparator.comparing(Nastup::getPocetak))
                .toList();
    }

    /**
     * @return svi nastupi poređani po vremenu početka
     */
    public List<Nastup> nadjiSveHronoloski() {
        return sviZapisi().stream()
                .sorted(Comparator.comparing(Nastup::getPocetak))
                .toList();
    }
}
