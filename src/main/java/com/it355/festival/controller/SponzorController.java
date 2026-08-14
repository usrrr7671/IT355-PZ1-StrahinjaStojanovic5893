package com.it355.festival.controller;

import com.it355.festival.model.NivoSponzorstva;
import com.it355.festival.model.Sponzor;
import com.it355.festival.service.PoslovnaGreska;
import com.it355.festival.service.SponzorService;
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
 * Kontroler za rad sa sponzorima festivala.
 */
@Controller
@RequestMapping("/sponzori")
public class SponzorController {

    private final SponzorService sponzorService;

    public SponzorController(SponzorService sponzorService) {
        this.sponzorService = sponzorService;
    }

    @ModelAttribute("nivoi")
    public NivoSponzorstva[] nivoi() {
        return NivoSponzorstva.values();
    }

    /**
     * Ispisuje sponzore, po potrebi samo one sa izabranog nivoa.
     *
     * @param nivo izabrani nivo sponzorstva, izostaje kada se traže svi sponzori
     */
    @GetMapping
    public String lista(@RequestParam(name = "nivo", required = false) NivoSponzorstva nivo, Model model) {
        model.addAttribute("sponzori", sponzorService.sviPoZnacaju(nivo));
        model.addAttribute("izabraniNivo", nivo);
        return "sponzori/lista";
    }

    @GetMapping("/novi")
    public String noviSponzor(Model model) {
        model.addAttribute("sponzor", new Sponzor());
        return "sponzori/forma";
    }

    @GetMapping("/{id}/izmena")
    public String izmena(@PathVariable Long id, Model model) {
        model.addAttribute("sponzor", sponzorService.nadji(id));
        return "sponzori/forma";
    }

    @PostMapping
    public String sacuvaj(@Valid @ModelAttribute("sponzor") Sponzor sponzor,
                          BindingResult rezultat,
                          RedirectAttributes preusmerenje) {
        if (rezultat.hasErrors()) {
            return "sponzori/forma";
        }

        boolean nov = sponzor.getId() == null;
        try {
            sponzorService.sacuvaj(sponzor);
        } catch (PoslovnaGreska greska) {
            Greske.upisi(rezultat, greska);
            return "sponzori/forma";
        }

        preusmerenje.addFlashAttribute("poruka", nov
                ? "Sponzor \"" + sponzor.getNaziv() + "\" je upisan."
                : "Izmene na sponzoru \"" + sponzor.getNaziv() + "\" su sačuvane.");
        return "redirect:/sponzori";
    }

    @PostMapping("/{id}/brisanje")
    public String obrisi(@PathVariable Long id, RedirectAttributes preusmerenje) {
        sponzorService.obrisi(id);
        preusmerenje.addFlashAttribute("poruka", "Sponzor je obrisan.");
        return "redirect:/sponzori";
    }
}
