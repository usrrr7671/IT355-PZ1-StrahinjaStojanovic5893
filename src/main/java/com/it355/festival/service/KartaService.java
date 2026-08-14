package com.it355.festival.service;

import com.it355.festival.config.FestivalPodesavanja;
import com.it355.festival.dto.PregledTipaKarte;
import com.it355.festival.model.Karta;
import com.it355.festival.model.TipKarte;
import com.it355.festival.repository.KartaRepozitorijum;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Poslovna pravila za prodaju ulaznica.
 *
 * <p>Ovde se, pored provera, obavlja i posao koji korisnik ne unosi ručno —
 * generisanje serijskog broja karte.</p>
 */
@Service
public class KartaService {

    /** Najveći dozvoljeni popust u odnosu na preporučenu cenu tipa karte. */
    private static final BigDecimal NAJMANJI_DEO_CENE = new BigDecimal("0.5");

    private final KartaRepozitorijum karte;
    private final FestivalPodesavanja podesavanja;

    public KartaService(KartaRepozitorijum karte, FestivalPodesavanja podesavanja) {
        this.karte = karte;
        this.podesavanja = podesavanja;
    }

    /**
     * @return sve prodate karte
     */
    public List<Karta> sveKarte() {
        return sveKarte(null);
    }

    /**
     * Vraća prodate karte jednog tipa ili sve prodate karte.
     *
     * @param tip traženi tip karte, ili {@code null} za sve tipove
     * @return karte koje odgovaraju izboru
     */
    public List<Karta> sveKarte(TipKarte tip) {
        return tip == null ? karte.nadjiSve() : karte.nadjiPoTipu(tip);
    }

    /**
     * @param id oznaka tražene karte
     * @return tražena karta
     * @throws ZapisNijeNadjen ako karta sa datom oznakom ne postoji
     */
    public Karta nadji(Long id) {
        return karte.nadjiPoId(id)
                .orElseThrow(() -> new ZapisNijeNadjen("Karta sa oznakom " + id + " ne postoji."));
    }

    /**
     * Evidentira prodaju nove karte ili čuva izmene postojeće.
     *
     * <p>Novoj karti se dodeljuje serijski broj sastavljen od godine prodaje, tipa karte
     * i njene oznake u skladištu. Pošto se oznake nikada ne ponavljaju, ni serijski broj
     * ne može da se ponovi. Kod izmene se zatečeni serijski broj zadržava — karta je već
     * odštampana i predata kupcu.</p>
     *
     * @param karta karta koja se čuva
     * @return sačuvana karta
     * @throws PoslovnaGreska ako cena ili datum prodaje krše pravila prodaje
     */
    public Karta sacuvaj(Karta karta) {
        karta.setImeKupca(Tekst.sredi(karta.getImeKupca()));
        karta.setEmail(Tekst.sredi(karta.getEmail()));

        proveriCenu(karta);
        proveriDatumProdaje(karta);

        boolean nova = karta.getId() == null;
        if (!nova) {
            karta.setSerijskiBroj(nadji(karta.getId()).getSerijskiBroj());
        }

        Karta sacuvana = karte.sacuvaj(karta);
        if (nova) {
            sacuvana.setSerijskiBroj("RG-%d-%s-%04d".formatted(
                    sacuvana.getDatumProdaje().getYear(),
                    sacuvana.getTip().name(),
                    sacuvana.getId()));
        }
        return sacuvana;
    }

    /**
     * Poništava prodatu kartu.
     *
     * @param id oznaka karte
     * @throws ZapisNijeNadjen ako karta ne postoji
     */
    public void obrisi(Long id) {
        nadji(id);
        karte.obrisi(id);
    }

    /**
     * Sastavlja pregled prodaje po tipovima karata.
     *
     * <p>Prikazuju se svi tipovi, i oni koji još nisu prodati, da bi se videlo
     * šta se ne prodaje.</p>
     *
     * @return zbirni podaci za svaki tip karte
     */
    public List<PregledTipaKarte> pregledPoTipovima() {
        List<PregledTipaKarte> pregled = new ArrayList<>();
        for (TipKarte tip : TipKarte.values()) {
            List<Karta> istogTipa = karte.nadjiPoTipu(tip);
            BigDecimal prihod = istogTipa.stream()
                    .map(Karta::getCena)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            pregled.add(new PregledTipaKarte(tip, istogTipa.size(), prihod));
        }
        return pregled;
    }

    /**
     * Cena sme da bude niža od preporučene, ali ne više nego upola — veći popust
     * je znak greške u kucanju, a ne poslovne odluke.
     */
    private void proveriCenu(Karta karta) {
        BigDecimal najmanja = karta.getTip().getPreporucenaCena().multiply(NAJMANJI_DEO_CENE);
        if (karta.getCena().compareTo(najmanja) < 0) {
            throw new PoslovnaGreska("cena", "Za tip \"" + karta.getTip().getNaziv()
                    + "\" cena ne može biti niža od " + najmanja.stripTrailingZeros().toPlainString()
                    + " RSD (preporučena cena je " + karta.getTip().getPreporucenaCena().toPlainString() + " RSD).");
        }
    }

    /**
     * Karta se ne može prodati posle poslednjeg dana festivala.
     */
    private void proveriDatumProdaje(Karta karta) {
        if (karta.getDatumProdaje().isAfter(podesavanja.getKraj())) {
            throw new PoslovnaGreska("datumProdaje",
                    "Karta se ne može prodati posle završetka festivala (" + podesavanja.getKraj() + ").");
        }
    }
}
