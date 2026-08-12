package com.it355.festival.repository;

import com.it355.festival.model.Karta;
import com.it355.festival.model.TipKarte;
import org.springframework.stereotype.Repository;
import org.springframework.web.context.annotation.ApplicationScope;

import java.util.List;

/**
 * Application scope skladište prodatih karata.
 */
@Repository
@ApplicationScope
public class KartaRepozitorijum extends ApstraktniMemorijskiRepozitorijum<Karta> {

    @Override
    protected Long procitajId(Karta karta) {
        return karta.getId();
    }

    @Override
    protected void postaviId(Karta karta, Long id) {
        karta.setId(id);
    }

    /**
     * @param tip traženi tip karte
     * @return sve prodate karte datog tipa
     */
    public List<Karta> nadjiPoTipu(TipKarte tip) {
        return nadjiSve().stream()
                .filter(karta -> karta.getTip() == tip)
                .toList();
    }

    /**
     * @param tip tip karte
     * @return broj prodatih karata datog tipa
     */
    public long prebrojPoTipu(TipKarte tip) {
        return sviZapisi().stream()
                .filter(karta -> karta.getTip() == tip)
                .count();
    }
}
