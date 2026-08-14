package com.it355.festival.service;

import com.it355.festival.model.Bend;
import com.it355.festival.model.Zanr;
import com.it355.festival.repository.BendRepozitorijum;
import com.it355.festival.repository.NastupRepozitorijum;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Poslovna pravila za rad sa bendovima.
 *
 * <p>Kontroler kroz ovaj servis obavlja sve četiri osnovne operacije, a servis pre
 * upisa proverava pravila koja model sam ne može da proveri jer zavise od ostalih
 * zapisa u skladištu.</p>
 */
@Service
public class BendService {

    private final BendRepozitorijum bendovi;
    private final NastupRepozitorijum nastupi;

    public BendService(BendRepozitorijum bendovi, NastupRepozitorijum nastupi) {
        this.bendovi = bendovi;
        this.nastupi = nastupi;
    }

    /**
     * @return svi bendovi, poređani po redosledu unosa
     */
    public List<Bend> sviBendovi() {
        return sviBendovi(null);
    }

    /**
     * Vraća bendove jednog žanra ili sve bendove.
     *
     * <p>Izdvajanje po žanru radi servis, a ne pogled — šablon dobija gotovu listu
     * i ostaje bez ijedne provere.</p>
     *
     * @param zanr traženi žanr, ili {@code null} za sve žanrove
     * @return bendovi koji odgovaraju izboru, poređani po redosledu unosa
     */
    public List<Bend> sviBendovi(Zanr zanr) {
        return zanr == null ? bendovi.nadjiSve() : bendovi.nadjiPoZanru(zanr);
    }

    /**
     * @param id oznaka traženog benda
     * @return traženi bend
     * @throws ZapisNijeNadjen ako bend sa datom oznakom ne postoji
     */
    public Bend nadji(Long id) {
        return bendovi.nadjiPoId(id)
                .orElseThrow(() -> new ZapisNijeNadjen("Bend sa oznakom " + id + " ne postoji."));
    }

    /**
     * Upisuje nov bend ili čuva izmene postojećeg.
     *
     * <p>Naziv benda mora biti jedinstven, jer se bend na rasporedu prepoznaje po nazivu.
     * Poređenje ne razlikuje velika i mala slova, pa "Crna Reka" i "crna reka" važe
     * kao isti bend.</p>
     *
     * @param bend bend koji se čuva
     * @return sačuvani bend
     * @throws PoslovnaGreska ako već postoji drugi bend sa istim nazivom
     */
    public Bend sacuvaj(Bend bend) {
        bend.setNaziv(Tekst.sredi(bend.getNaziv()));
        bend.setZemljaPorekla(Tekst.sredi(bend.getZemljaPorekla()));
        bend.setOpis(Tekst.sredi(bend.getOpis()));

        bendovi.nadjiPoNazivu(bend.getNaziv())
                .filter(postojeci -> !postojeci.getId().equals(bend.getId()))
                .ifPresent(postojeci -> {
                    throw new PoslovnaGreska("naziv",
                            "Bend pod nazivom \"" + postojeci.getNaziv() + "\" je već prijavljen.");
                });

        return bendovi.sacuvaj(bend);
    }

    /**
     * Briše bend, ali samo ako nije zakazan ni na jednom nastupu.
     *
     * <p>Brisanje benda koji je na rasporedu ostavilo bi nastupe bez izvođača, pa se
     * takav zahtev odbija i od korisnika se traži da prvo otkaže nastupe.</p>
     *
     * @param id oznaka benda koji se briše
     * @throws ZapisNijeNadjen ako bend ne postoji
     * @throws PoslovnaGreska ako bend ima zakazane nastupe
     */
    public void obrisi(Long id) {
        Bend bend = nadji(id);

        int brojNastupa = nastupi.nadjiPoBendu(id).size();
        if (brojNastupa > 0) {
            throw new PoslovnaGreska("Bend \"" + bend.getNaziv() + "\" ne može biti obrisan jer ima "
                    + brojNastupa + " zakazan(ih) nastup(a). Prvo otkažite nastupe.");
        }

        bendovi.obrisi(id);
    }
}
