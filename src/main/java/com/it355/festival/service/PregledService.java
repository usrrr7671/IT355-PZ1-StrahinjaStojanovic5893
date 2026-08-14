package com.it355.festival.service;

import com.it355.festival.dto.NastupNaRasporedu;
import com.it355.festival.dto.StatistikaFestivala;
import com.it355.festival.model.Karta;
import com.it355.festival.model.Nastup;
import com.it355.festival.model.Sponzor;
import com.it355.festival.repository.BendRepozitorijum;
import com.it355.festival.repository.BinaRepozitorijum;
import com.it355.festival.repository.KartaRepozitorijum;
import com.it355.festival.repository.NastupRepozitorijum;
import com.it355.festival.repository.SponzorRepozitorijum;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Priprema zbirni pregled festivala za početnu stranicu.
 *
 * <p>Servis spaja podatke iz više repozitorijuma i pretvara ih u oblik koji pogled
 * može direktno da ispiše. Kontroleri zato ostaju kratki, a u šablonima nema računanja
 * ni pretraživanja.</p>
 */
@Service
public class PregledService {

    private final BendRepozitorijum bendovi;
    private final BinaRepozitorijum bine;
    private final NastupRepozitorijum nastupi;
    private final KartaRepozitorijum karte;
    private final SponzorRepozitorijum sponzori;
    private final NastupService nastupService;

    public PregledService(BendRepozitorijum bendovi,
                          BinaRepozitorijum bine,
                          NastupRepozitorijum nastupi,
                          KartaRepozitorijum karte,
                          SponzorRepozitorijum sponzori,
                          NastupService nastupService) {
        this.bendovi = bendovi;
        this.bine = bine;
        this.nastupi = nastupi;
        this.karte = karte;
        this.sponzori = sponzori;
        this.nastupService = nastupService;
    }

    /**
     * @return zbirni brojevi o festivalu
     */
    public StatistikaFestivala statistika() {
        return new StatistikaFestivala(
                bendovi.prebroj(),
                bine.prebroj(),
                nastupi.prebroj(),
                karte.prebroj(),
                prihodOdKarata(),
                sponzori.prebroj(),
                podrskaSponzora());
    }

    /**
     * Sastavlja ceo raspored nastupa, grupisan po danima festivala.
     *
     * @return raspored po danima, u hronološkom redosledu
     */
    public Map<LocalDate, List<NastupNaRasporedu>> rasporedPoDanima() {
        return rasporedPoDanima(null);
    }

    /**
     * Sastavlja raspored nastupa jedne bine ili celog festivala.
     *
     * <p>Redosled dana i redosled nastupa unutar dana su hronološki, pa se koristi
     * {@link LinkedHashMap} koji pamti redosled ubacivanja. Dan u kome posle
     * izdvajanja bine ne ostane nijedan nastup uopšte se ne upisuje u mapu, pa
     * pogled ne mora da proverava prazne dane.</p>
     *
     * @param binaId oznaka bine čiji se raspored traži, ili {@code null} za sve bine
     * @return raspored po danima, u hronološkom redosledu
     */
    public Map<LocalDate, List<NastupNaRasporedu>> rasporedPoDanima(Long binaId) {
        Map<LocalDate, List<NastupNaRasporedu>> raspored = new LinkedHashMap<>();
        for (Nastup nastup : nastupi.nadjiSveHronoloski()) {
            if (binaId != null && !binaId.equals(nastup.getBinaId())) {
                continue;
            }
            LocalDate dan = nastup.getPocetak().toLocalDate();
            raspored.computeIfAbsent(dan, kljuc -> new ArrayList<>()).add(nastupService.uPrikaz(nastup));
        }
        return raspored;
    }

    private BigDecimal prihodOdKarata() {
        return karte.nadjiSve().stream()
                .map(Karta::getCena)
                .filter(cena -> cena != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal podrskaSponzora() {
        return sponzori.nadjiSve().stream()
                .map(Sponzor::getIznosPodrske)
                .filter(iznos -> iznos != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
