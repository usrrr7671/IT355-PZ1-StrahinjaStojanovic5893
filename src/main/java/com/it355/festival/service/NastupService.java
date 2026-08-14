package com.it355.festival.service;

import com.it355.festival.config.FestivalPodesavanja;
import com.it355.festival.dto.NastupNaRasporedu;
import com.it355.festival.model.Bend;
import com.it355.festival.model.Bina;
import com.it355.festival.model.Nastup;
import com.it355.festival.repository.BendRepozitorijum;
import com.it355.festival.repository.BinaRepozitorijum;
import com.it355.festival.repository.NastupRepozitorijum;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Poslovna pravila za zakazivanje nastupa.
 *
 * <p>Nastup povezuje bend, binu i termin, pa se ovde nalazi i najviše pravila:
 * proverava se da li povezani zapisi uopšte postoje, da li termin pada u dane festivala
 * i da li se nastup sudara sa nekim već zakazanim. Sve te provere zavise od drugih
 * zapisa, pa im mesto nije u modelu nego u servisu.</p>
 */
@Service
public class NastupService {

    /** Format vremena u porukama o sudaru termina, npr. "20:00". */
    private static final DateTimeFormatter SAT = DateTimeFormatter.ofPattern("HH:mm");

    private final NastupRepozitorijum nastupi;
    private final BendRepozitorijum bendovi;
    private final BinaRepozitorijum bine;
    private final FestivalPodesavanja podesavanja;

    public NastupService(NastupRepozitorijum nastupi,
                         BendRepozitorijum bendovi,
                         BinaRepozitorijum bine,
                         FestivalPodesavanja podesavanja) {
        this.nastupi = nastupi;
        this.bendovi = bendovi;
        this.bine = bine;
        this.podesavanja = podesavanja;
    }

    /**
     * @return svi nastupi u hronološkom redosledu, pripremljeni za prikaz
     */
    public List<NastupNaRasporedu> sviZaPrikaz() {
        return nastupi.nadjiSveHronoloski().stream()
                .map(this::uPrikaz)
                .toList();
    }

    /**
     * @param id oznaka traženog nastupa
     * @return traženi nastup
     * @throws ZapisNijeNadjen ako nastup sa datom oznakom ne postoji
     */
    public Nastup nadji(Long id) {
        return nastupi.nadjiPoId(id)
                .orElseThrow(() -> new ZapisNijeNadjen("Nastup sa oznakom " + id + " ne postoji."));
    }

    /**
     * Zakazuje nov nastup ili čuva izmene postojećeg, uz sve provere rasporeda.
     *
     * @param nastup nastup koji se čuva
     * @return sačuvani nastup
     * @throws PoslovnaGreska ako je prekršeno neko od pravila zakazivanja
     */
    public Nastup sacuvaj(Nastup nastup) {
        nastup.setNapomena(Tekst.sredi(nastup.getNapomena()));

        Bend bend = bendovi.nadjiPoId(nastup.getBendId())
                .orElseThrow(() -> new PoslovnaGreska("bendId", "Izabrani bend više ne postoji."));
        Bina bina = bine.nadjiPoId(nastup.getBinaId())
                .orElseThrow(() -> new PoslovnaGreska("binaId", "Izabrana bina više ne postoji."));

        proveriTermin(nastup);
        proveriZauzetostBine(nastup, bina);
        proveriZauzetostBenda(nastup, bend);

        return nastupi.sacuvaj(nastup);
    }

    /**
     * Otkazuje nastup.
     *
     * @param id oznaka nastupa
     * @throws ZapisNijeNadjen ako nastup ne postoji
     */
    public void obrisi(Long id) {
        nadji(id);
        nastupi.obrisi(id);
    }

    /**
     * Termin mora da počne u nekom od dana festivala.
     *
     * <p>Kraj se namerno ne proverava — nastup koji počne pred ponoć poslednjeg dana
     * sme da se završi u ranim jutarnjim satima.</p>
     */
    private void proveriTermin(Nastup nastup) {
        if (!podesavanja.uOkviruFestivala(nastup.getPocetak().toLocalDate())) {
            throw new PoslovnaGreska("pocetak", "Nastup mora početi u toku festivala, između "
                    + podesavanja.getPocetak() + " i " + podesavanja.getKraj() + ".");
        }
    }

    /**
     * Na jednoj bini u istom trenutku može svirati samo jedan bend.
     */
    private void proveriZauzetostBine(Nastup nastup, Bina bina) {
        for (Nastup zakazan : nastupi.nadjiPoBini(bina.getId())) {
            if (isti(zakazan, nastup) || !preklapaju(zakazan, nastup)) {
                continue;
            }
            String nazivBenda = bendovi.nadjiPoId(zakazan.getBendId())
                    .map(Bend::getNaziv)
                    .orElse("drugi bend");
            throw new PoslovnaGreska("pocetak", "Bina \"" + bina.getNaziv() + "\" je zauzeta — "
                    + nazivBenda + " svira od " + zakazan.getPocetak().format(SAT)
                    + " do " + zakazan.getKraj().format(SAT) + ".");
        }
    }

    /**
     * Isti bend ne može u istom terminu svirati na dve bine.
     */
    private void proveriZauzetostBenda(Nastup nastup, Bend bend) {
        for (Nastup zakazan : nastupi.nadjiPoBendu(bend.getId())) {
            if (isti(zakazan, nastup) || !preklapaju(zakazan, nastup)) {
                continue;
            }
            String nazivBine = bine.nadjiPoId(zakazan.getBinaId())
                    .map(Bina::getNaziv)
                    .orElse("drugoj bini");
            throw new PoslovnaGreska("pocetak", "Bend \"" + bend.getNaziv() + "\" u tom terminu već svira na "
                    + nazivBine + ", od " + zakazan.getPocetak().format(SAT)
                    + " do " + zakazan.getKraj().format(SAT) + ".");
        }
    }

    /**
     * Kod izmene se nastup poredi i sa samim sobom, pa se taj slučaj preskače.
     */
    private boolean isti(Nastup zakazan, Nastup nastup) {
        return zakazan.getId().equals(nastup.getId());
    }

    /**
     * Dva termina se preklapaju ako svaki počinje pre nego što se onaj drugi završi.
     * Termini koji se dodiruju (jedan počinje tačno kada se drugi završi) nisu sudar.
     */
    private boolean preklapaju(Nastup prvi, Nastup drugi) {
        LocalDateTime pocetakPrvog = prvi.getPocetak();
        LocalDateTime pocetakDrugog = drugi.getPocetak();
        return pocetakPrvog.isBefore(drugi.getKraj()) && pocetakDrugog.isBefore(prvi.getKraj());
    }

    /**
     * Pretvara nastup u zapis za prikaz, dodajući nazive benda i bine.
     *
     * <p>Pogled tako dobija gotov red tabele i ne mora sam da traži povezane zapise.</p>
     *
     * @param nastup nastup iz skladišta
     * @return red rasporeda spreman za ispis
     */
    public NastupNaRasporedu uPrikaz(Nastup nastup) {
        String nazivBenda = bendovi.nadjiPoId(nastup.getBendId())
                .map(Bend::getNaziv)
                .orElse("Bend je uklonjen");
        String nazivBine = bine.nadjiPoId(nastup.getBinaId())
                .map(Bina::getNaziv)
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
}
