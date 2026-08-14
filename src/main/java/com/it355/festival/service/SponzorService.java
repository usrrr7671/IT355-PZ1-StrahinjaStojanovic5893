package com.it355.festival.service;

import com.it355.festival.model.NivoSponzorstva;
import com.it355.festival.model.Sponzor;
import com.it355.festival.repository.SponzorRepozitorijum;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Poslovna pravila za rad sa sponzorima.
 */
@Service
public class SponzorService {

    private final SponzorRepozitorijum sponzori;

    public SponzorService(SponzorRepozitorijum sponzori) {
        this.sponzori = sponzori;
    }

    /**
     * @return sponzori poređani po značaju paketa, pa po iznosu podrške
     */
    public List<Sponzor> sviPoZnacaju() {
        return sviPoZnacaju(null);
    }

    /**
     * Vraća sponzore jednog nivoa ili sve sponzore.
     *
     * <p>Izdvajanje se radi nad već poređanom listom, pa i izdvojeni sponzori
     * ostaju poređani po iznosu podrške.</p>
     *
     * @param nivo traženi nivo sponzorstva, ili {@code null} za sve nivoe
     * @return sponzori koji odgovaraju izboru
     */
    public List<Sponzor> sviPoZnacaju(NivoSponzorstva nivo) {
        return sponzori.nadjiSvePoZnacaju().stream()
                .filter(sponzor -> nivo == null || sponzor.getNivo() == nivo)
                .toList();
    }

    /**
     * @param id oznaka traženog sponzora
     * @return traženi sponzor
     * @throws ZapisNijeNadjen ako sponzor sa datom oznakom ne postoji
     */
    public Sponzor nadji(Long id) {
        return sponzori.nadjiPoId(id)
                .orElseThrow(() -> new ZapisNijeNadjen("Sponzor sa oznakom " + id + " ne postoji."));
    }

    /**
     * Upisuje novog sponzora ili čuva izmene postojećeg.
     *
     * <p>Pored jedinstvenog naziva, pazi se i na to da festival ima najviše jednog
     * generalnog pokrovitelja — taj paket je po ugovoru jedinstven.</p>
     *
     * @param sponzor sponzor koji se čuva
     * @return sačuvani sponzor
     * @throws PoslovnaGreska ako je naziv zauzet ili generalni pokrovitelj već postoji
     */
    public Sponzor sacuvaj(Sponzor sponzor) {
        sponzor.setNaziv(Tekst.sredi(sponzor.getNaziv()));
        sponzor.setKontaktEmail(Tekst.sredi(sponzor.getKontaktEmail()));
        sponzor.setSajt(Tekst.sredi(sponzor.getSajt()));

        proveriNaziv(sponzor);
        proveriGeneralnogPokrovitelja(sponzor);

        return sponzori.sacuvaj(sponzor);
    }

    /**
     * Briše sponzora.
     *
     * @param id oznaka sponzora
     * @throws ZapisNijeNadjen ako sponzor ne postoji
     */
    public void obrisi(Long id) {
        nadji(id);
        sponzori.obrisi(id);
    }

    private void proveriNaziv(Sponzor sponzor) {
        boolean nazivZauzet = sponzori.nadjiSve().stream()
                .filter(postojeci -> !postojeci.getId().equals(sponzor.getId()))
                .anyMatch(postojeci -> postojeci.getNaziv().equalsIgnoreCase(sponzor.getNaziv()));

        if (nazivZauzet) {
            throw new PoslovnaGreska("naziv", "Sponzor pod nazivom \"" + sponzor.getNaziv() + "\" je već upisan.");
        }
    }

    private void proveriGeneralnogPokrovitelja(Sponzor sponzor) {
        if (sponzor.getNivo() != NivoSponzorstva.GENERALNI) {
            return;
        }

        sponzori.nadjiPoNivou(NivoSponzorstva.GENERALNI).stream()
                .filter(postojeci -> !postojeci.getId().equals(sponzor.getId()))
                .findFirst()
                .ifPresent(postojeci -> {
                    throw new PoslovnaGreska("nivo", "Generalni pokrovitelj je već ugovoren — \""
                            + postojeci.getNaziv() + "\". Izaberite drugi nivo.");
                });
    }
}
