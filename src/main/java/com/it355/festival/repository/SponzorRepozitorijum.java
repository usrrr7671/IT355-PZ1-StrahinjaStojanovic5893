package com.it355.festival.repository;

import com.it355.festival.model.NivoSponzorstva;
import com.it355.festival.model.Sponzor;
import org.springframework.stereotype.Repository;
import org.springframework.web.context.annotation.ApplicationScope;

import java.util.Comparator;
import java.util.List;

/**
 * Application scope skladište sponzora.
 */
@Repository
@ApplicationScope
public class SponzorRepozitorijum extends ApstraktniMemorijskiRepozitorijum<Sponzor> {

    @Override
    protected Long procitajId(Sponzor sponzor) {
        return sponzor.getId();
    }

    @Override
    protected void postaviId(Sponzor sponzor, Long id) {
        sponzor.setId(id);
    }

    /**
     * @param nivo traženi nivo sponzorstva
     * @return svi sponzori na datom nivou
     */
    public List<Sponzor> nadjiPoNivou(NivoSponzorstva nivo) {
        return nadjiSve().stream()
                .filter(sponzor -> sponzor.getNivo() == nivo)
                .toList();
    }

    /**
     * @return sponzori poređani po značaju paketa, pa po iznosu podrške opadajuće
     */
    public List<Sponzor> nadjiSvePoZnacaju() {
        return sviZapisi().stream()
                .sorted(Comparator.comparing(Sponzor::getNivo)
                        .thenComparing(Sponzor::getIznosPodrske, Comparator.reverseOrder()))
                .toList();
    }
}
