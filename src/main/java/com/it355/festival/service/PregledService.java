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

    public PregledService(BendRepozitorijum bendovi,
                          BinaRepozitorijum bine,
                          NastupRepozitorijum nastupi,
                          KartaRepozitorijum karte,
                          SponzorRepozitorijum sponzori) {
        this.bendovi = bendovi;
        this.bine = bine;
        this.nastupi = nastupi;
        this.karte = karte;
        this.sponzori = sponzori;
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
     * <p>Redosled dana i redosled nastupa unutar dana su hronološki, pa se koristi
     * {@link LinkedHashMap} koji pamti redosled ubacivanja.</p>
     *
     * @return raspored po danima, u hronološkom redosledu
     */
    public Map<LocalDate, List<NastupNaRasporedu>> rasporedPoDanima() {
        Map<LocalDate, List<NastupNaRasporedu>> raspored = new LinkedHashMap<>();
        for (Nastup nastup : nastupi.nadjiSveHronoloski()) {
            LocalDate dan = nastup.getPocetak().toLocalDate();
            raspored.computeIfAbsent(dan, kljuc -> new ArrayList<>()).add(uPrikaz(nastup));
        }
        return raspored;
    }

    /**
     * Pretvara nastup u zapis za prikaz, dodajući nazive benda i bine.
     *
     * @param nastup nastup iz skladišta
     * @return red rasporeda spreman za ispis
     */
    private NastupNaRasporedu uPrikaz(Nastup nastup) {
        String nazivBenda = bendovi.nadjiPoId(nastup.getBendId())
                .map(bend -> bend.getNaziv())
                .orElse("Bend je uklonjen");
        String nazivBine = bine.nadjiPoId(nastup.getBinaId())
                .map(bina -> bina.getNaziv())
                .orElse("Bina je uklonjena");

        return new NastupNaRasporedu(
                nastup.getId(),
                nazivBenda,
                nazivBine,
                nastup.getPocetak(),
                nastup.getKraj(),
                nastup.getTrajanjeMinuta(),
                nastup.getNapomena());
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
