package com.it355.festival.controller;

import com.it355.festival.model.Karta;
import com.it355.festival.model.TipKarte;
import com.it355.festival.service.KartaService;
import com.it355.festival.service.PoslovnaGreska;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Kontroler za prodaju i evidenciju ulaznica.
 */
@Controller
@RequestMapping("/karte")
public class KartaController {

    private final KartaService kartaService;

    public KartaController(KartaService kartaService) {
        this.kartaService = kartaService;
    }

    @ModelAttribute("tipoviKarata")
    public TipKarte[] tipoviKarata() {
        return TipKarte.values();
    }

    /**
     * Ispisuje prodate karte, po potrebi samo one izabranog tipa.
     *
     * <p>Zbir po tipovima se ne sužava — on i dalje pokazuje celu prodaju, jer bi
     * inače izbor tipa sakrio podatak sa kojim se izabrani tip poredi.</p>
     *
     * @param tip izabrani tip karte, izostaje kada se traže sve karte
     */
    @GetMapping
    public String lista(@RequestParam(name = "tip", required = false) TipKarte tip, Model model) {
        model.addAttribute("karte", kartaService.sveKarte(tip));
        model.addAttribute("izabraniTip", tip);
        model.addAttribute("pregledPoTipovima", kartaService.pregledPoTipovima());
        return "karte/lista";
    }

    /**
     * Nova karta se otvara sa preporučenom cenom dnevne ulaznice, koju prodavac
     * po potrebi menja.
     */
    @GetMapping("/nova")
    public String novaKarta(Model model) {
        Karta karta = new Karta();
        karta.setTip(TipKarte.DNEVNA);
        karta.setCena(TipKarte.DNEVNA.getPreporucenaCena());
        model.addAttribute("karta", karta);
        return "karte/forma";
    }

    @GetMapping("/{id}/izmena")
    public String izmena(@PathVariable Long id, Model model) {
        model.addAttribute("karta", kartaService.nadji(id));
        return "karte/forma";
    }

    @PostMapping
    public String sacuvaj(@Valid @ModelAttribute("karta") Karta karta,
                          BindingResult rezultat,
                          RedirectAttributes preusmerenje) {
        if (rezultat.hasErrors()) {
            return "karte/forma";
        }

        boolean nova = karta.getId() == null;
        try {
            Karta sacuvana = kartaService.sacuvaj(karta);
            preusmerenje.addFlashAttribute("poruka", nova
                    ? "Karta " + sacuvana.getSerijskiBroj() + " je prodata."
                    : "Izmene na karti " + sacuvana.getSerijskiBroj() + " su sačuvane.");
        } catch (PoslovnaGreska greska) {
            Greske.upisi(rezultat, greska);
            return "karte/forma";
        }

        return "redirect:/karte";
    }

    @PostMapping("/{id}/brisanje")
    public String obrisi(@PathVariable Long id, RedirectAttributes preusmerenje) {
        kartaService.obrisi(id);
        preusmerenje.addFlashAttribute("poruka", "Karta je poništena.");
        return "redirect:/karte";
    }
}
