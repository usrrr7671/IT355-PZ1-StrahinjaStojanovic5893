package com.it355.festival.controller;

import com.it355.festival.config.FestivalPodesavanja;
import com.it355.festival.model.Bend;
import com.it355.festival.model.Bina;
import com.it355.festival.model.Nastup;
import com.it355.festival.service.BendService;
import com.it355.festival.service.BinaService;
import com.it355.festival.service.NastupService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Kontroler za zakazivanje nastupa.
 *
 * <p>Forma nudi padajuće spiskove bendova i bina, pa ovaj kontroler, pored svog,
 * koristi i servise ta dva dela aplikacije — ali samo da bi popunio spiskove,
 * dok o samom zakazivanju odlučuje {@link NastupService}.</p>
 */
@Controller
@RequestMapping("/nastupi")
public class NastupController {

    /** Sat u koji se najčešće zakazuje prvi nastup, ponuđen kao polazna vrednost. */
    private static final int PODRAZUMEVANI_SAT = 20;

    private final NastupService nastupService;
    private final BendService bendService;
    private final BinaService binaService;
    private final FestivalPodesavanja podesavanja;

    public NastupController(NastupService nastupService,
                            BendService bendService,
                            BinaService binaService,
                            FestivalPodesavanja podesavanja) {
        this.nastupService = nastupService;
        this.bendService = bendService;
        this.binaService = binaService;
        this.podesavanja = podesavanja;
    }

    @ModelAttribute("sviBendovi")
    public List<Bend> sviBendovi() {
        return bendService.sviBendovi();
    }

    @ModelAttribute("sveBine")
    public List<Bina> sveBine() {
        return binaService.sveBine();
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("nastupi", nastupService.sviZaPrikaz());
        return "nastupi/lista";
    }

    @GetMapping("/novi")
    public String noviNastup(Model model) {
        Nastup nastup = new Nastup();
        nastup.setPocetak(podesavanja.getPocetak().atTime(PODRAZUMEVANI_SAT, 0));
        model.addAttribute("nastup", nastup);
        return "nastupi/forma";
    }

    @GetMapping("/{id}/izmena")
    public String izmena(@PathVariable Long id, Model model) {
        model.addAttribute("nastup", nastupService.nadji(id));
        return "nastupi/forma";
    }

    @PostMapping
    public String sacuvaj(@Valid @ModelAttribute("nastup") Nastup nastup,
                          BindingResult rezultat,
                          RedirectAttributes preusmerenje) {
        if (rezultat.hasErrors()) {
            return "nastupi/forma";
        }

        boolean nov = nastup.getId() == null;
        try {
            nastupService.sacuvaj(nastup);
        } catch (PoslovnaGreska greska) {
            Greske.upisi(rezultat, greska);
            return "nastupi/forma";
        }

        preusmerenje.addFlashAttribute("poruka", nov
                ? "Nastup je zakazan."
                : "Izmene na nastupu su sačuvane.");
        return "redirect:/nastupi";
    }

    @PostMapping("/{id}/brisanje")
    public String obrisi(@PathVariable Long id, RedirectAttributes preusmerenje) {
        nastupService.obrisi(id);
        preusmerenje.addFlashAttribute("poruka", "Nastup je otkazan.");
        return "redirect:/nastupi";
    }
}
