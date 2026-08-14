package com.it355.festival.service;

import com.it355.festival.model.Bina;
import com.it355.festival.repository.BinaRepozitorijum;
import com.it355.festival.repository.NastupRepozitorijum;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Poslovna pravila za rad sa binama.
 */
@Service
public class BinaService {

    private final BinaRepozitorijum bine;
    private final NastupRepozitorijum nastupi;

    public BinaService(BinaRepozitorijum bine, NastupRepozitorijum nastupi) {
        this.bine = bine;
        this.nastupi = nastupi;
    }

    /**
     * @return sve bine, poređane po redosledu unosa
     */
    public List<Bina> sveBine() {
        return bine.nadjiSve();
    }

    /**
     * @param id oznaka tražene bine
     * @return tražena bina
     * @throws ZapisNijeNadjen ako bina sa datom oznakom ne postoji
     */
    public Bina nadji(Long id) {
        return bine.nadjiPoId(id)
                .orElseThrow(() -> new ZapisNijeNadjen("Bina sa oznakom " + id + " ne postoji."));
    }

    /**
     * Upisuje novu binu ili čuva izmene postojeće.
     *
     * @param bina bina koja se čuva
     * @return sačuvana bina
     * @throws PoslovnaGreska ako već postoji druga bina sa istim nazivom
     */
    public Bina sacuvaj(Bina bina) {
        bina.setNaziv(Tekst.sredi(bina.getNaziv()));
        bina.setLokacija(Tekst.sredi(bina.getLokacija()));

        bine.nadjiPoNazivu(bina.getNaziv())
                .filter(postojeca -> !postojeca.getId().equals(bina.getId()))
                .ifPresent(postojeca -> {
                    throw new PoslovnaGreska("naziv",
                            "Bina pod nazivom \"" + postojeca.getNaziv() + "\" već postoji.");
                });

        return bine.sacuvaj(bina);
    }

    /**
     * Briše binu, ali samo ako na njoj nema zakazanih nastupa.
     *
     * @param id oznaka bine koja se briše
     * @throws ZapisNijeNadjen ako bina ne postoji
     * @throws PoslovnaGreska ako bina ima zakazane nastupe
     */
    public void obrisi(Long id) {
        Bina bina = nadji(id);

        int brojNastupa = nastupi.nadjiPoBini(id).size();
        if (brojNastupa > 0) {
            throw new PoslovnaGreska("Bina \"" + bina.getNaziv() + "\" ne može biti obrisana jer na njoj ima "
                    + brojNastupa + " zakazan(ih) nastup(a). Prvo otkažite ili premestite nastupe.");
        }

        bine.obrisi(id);
    }
}
