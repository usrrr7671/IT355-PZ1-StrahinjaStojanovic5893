package com.it355.festival.config;

import com.it355.festival.model.Bend;
import com.it355.festival.model.Bina;
import com.it355.festival.model.Karta;
import com.it355.festival.model.Nastup;
import com.it355.festival.model.NivoSponzorstva;
import com.it355.festival.model.Sponzor;
import com.it355.festival.model.TipKarte;
import com.it355.festival.model.Zanr;
import com.it355.festival.repository.BendRepozitorijum;
import com.it355.festival.repository.BinaRepozitorijum;
import com.it355.festival.repository.KartaRepozitorijum;
import com.it355.festival.repository.NastupRepozitorijum;
import com.it355.festival.repository.SponzorRepozitorijum;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Puni application scope skladišta demonstracionim podacima pri pokretanju aplikacije.
 *
 * <p>Pošto se ne koristi baza podataka, svi podaci nestaju gašenjem aplikacije.
 * Zato se pri svakom pokretanju upisuje isti početni skup, kako aplikacija ne bi
 * bila prazna prilikom prvog otvaranja.</p>
 *
 * <p>Podaci se upisuju direktno kroz repozitorijume, namerno zaobilazeći servisni sloj —
 * reč je o poznatom, unapred proverenom skupu podataka za koji poslovne provere nisu potrebne.</p>
 */
@Component
public class PocetniPodaci implements ApplicationRunner {

    private final BendRepozitorijum bendovi;
    private final BinaRepozitorijum bine;
    private final NastupRepozitorijum nastupi;
    private final KartaRepozitorijum karte;
    private final SponzorRepozitorijum sponzori;
    private final FestivalPodesavanja podesavanja;

    public PocetniPodaci(BendRepozitorijum bendovi,
                         BinaRepozitorijum bine,
                         NastupRepozitorijum nastupi,
                         KartaRepozitorijum karte,
                         SponzorRepozitorijum sponzori,
                         FestivalPodesavanja podesavanja) {
        this.bendovi = bendovi;
        this.bine = bine;
        this.nastupi = nastupi;
        this.karte = karte;
        this.sponzori = sponzori;
        this.podesavanja = podesavanja;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (bendovi.prebroj() > 0) {
            return;
        }

        ucitajBendove();
        ucitajBine();
        ucitajNastupe();
        ucitajKarte();
        ucitajSponzore();
    }

    private void ucitajBendove() {
        bendovi.sacuvaj(new Bend(null, "Severni Vetar", Zanr.ROK, "Srbija", 5,
                "Bend osnovan u Novom Sadu, poznat po energičnim koncertima i gitarskom zvuku."));
        bendovi.sacuvaj(new Bend(null, "Neon Kolektiv", Zanr.ELEKTRONSKA, "Nemačka", 3,
                "Berlinski trio koji spaja tehno ritmove sa živim instrumentima."));
        bendovi.sacuvaj(new Bend(null, "Bez Naslova", Zanr.POP, "Srbija", 4,
                "Pop sastav mlađe generacije sa nekoliko regionalnih hitova."));
        bendovi.sacuvaj(new Bend(null, "Crna Reka", Zanr.METAL, "Hrvatska", 5,
                "Metal grupa sa dugom koncertnom karijerom na festivalima u regionu."));
        bendovi.sacuvaj(new Bend(null, "Ulični Pesnici", Zanr.HIP_HOP, "Srbija", 2,
                "Hip-hop duo prepoznatljiv po tekstovima o svakodnevnom životu u gradu."));
        bendovi.sacuvaj(new Bend(null, "Plavi Sat", Zanr.DZEZ, "Francuska", 6,
                "Džez sastav iz Liona, redovan gost evropskih letnjih festivala."));
    }

    private void ucitajBine() {
        bine.sacuvaj(new Bina(null, "Glavna bina", "Istočni plato", 15000, false));
        bine.sacuvaj(new Bina(null, "Klub bina", "Hala 2", 1200, true));
        bine.sacuvaj(new Bina(null, "Akustična bina", "Park kod jezera", 600, true));
    }

    private void ucitajNastupe() {
        LocalDate prviDan = podesavanja.getPocetak();
        LocalDate drugiDan = prviDan.plusDays(1);
        LocalDate treciDan = prviDan.plusDays(2);

        // Prvi dan festivala
        nastupi.sacuvaj(new Nastup(null, 1L, 1L, termin(prviDan, 20, 0), 90, "Otvaranje festivala."));
        nastupi.sacuvaj(new Nastup(null, 2L, 1L, termin(prviDan, 22, 0), 120, "Glavni nastup prve večeri."));
        nastupi.sacuvaj(new Nastup(null, 5L, 2L, termin(prviDan, 21, 0), 60, null));

        // Drugi dan festivala
        nastupi.sacuvaj(new Nastup(null, 6L, 3L, termin(drugiDan, 19, 0), 75, "Nastup uz zalazak sunca."));
        nastupi.sacuvaj(new Nastup(null, 4L, 1L, termin(drugiDan, 20, 30), 90, null));
        nastupi.sacuvaj(new Nastup(null, 2L, 2L, termin(drugiDan, 23, 0), 90, "Noćni set."));

        // Treći dan festivala
        nastupi.sacuvaj(new Nastup(null, 6L, 3L, termin(treciDan, 18, 30), 60, null));
        nastupi.sacuvaj(new Nastup(null, 3L, 1L, termin(treciDan, 21, 0), 80, "Zatvaranje festivala."));
    }

    private void ucitajKarte() {
        int redniBroj = 0;
        karte.sacuvaj(kartaZa(++redniBroj, TipKarte.VIKEND, "Milica Jovanović", "milica.jovanovic@example.com", 12));
        karte.sacuvaj(kartaZa(++redniBroj, TipKarte.VIKEND, "Nikola Petrović", "nikola.petrovic@example.com", 11));
        karte.sacuvaj(kartaZa(++redniBroj, TipKarte.DNEVNA, "Ana Marković", "ana.markovic@example.com", 9));
        karte.sacuvaj(kartaZa(++redniBroj, TipKarte.VIP, "Stefan Ilić", "stefan.ilic@example.com", 7));
        karte.sacuvaj(kartaZa(++redniBroj, TipKarte.DNEVNA, "Jelena Simić", "jelena.simic@example.com", 5));
    }

    private void ucitajSponzore() {
        sponzori.sacuvaj(new Sponzor(null, "Telekomunikacije Plus", NivoSponzorstva.GENERALNI,
                new BigDecimal("4500000"), "marketing@telekomplus.example.com", "https://telekomplus.example.com"));
        sponzori.sacuvaj(new Sponzor(null, "Rečna Pivara", NivoSponzorstva.ZLATNI,
                new BigDecimal("1800000"), "sponzorstva@recnapivara.example.com", "https://recnapivara.example.com"));
        sponzori.sacuvaj(new Sponzor(null, "Gradski Prevoz", NivoSponzorstva.SREBRNI,
                new BigDecimal("700000"), "kontakt@gradskiprevoz.example.com", null));
        sponzori.sacuvaj(new Sponzor(null, "Studio Zvuk", NivoSponzorstva.BRONZANI,
                new BigDecimal("250000"), "info@studiozvuk.example.com", "https://studiozvuk.example.com"));
    }

    private LocalDateTime termin(LocalDate dan, int sat, int minut) {
        return LocalDateTime.of(dan, LocalTime.of(sat, minut));
    }

    private Karta kartaZa(int redniBroj, TipKarte tip, String imeKupca, String email, int danaRanije) {
        String serijskiBroj = "RG-%d-%s-%04d".formatted(
                podesavanja.getPocetak().getYear(), tip.name(), redniBroj);
        return new Karta(null, serijskiBroj, tip, tip.getPreporucenaCena(), imeKupca, email,
                LocalDate.now().minusDays(danaRanije));
    }
}
