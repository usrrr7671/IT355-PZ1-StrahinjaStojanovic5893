package com.it355.festival.controller;

import com.it355.festival.model.Bend;
import com.it355.festival.model.Zanr;
import com.it355.festival.service.BendService;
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
 * Kontroler za rad sa bendovima.
 */
@Controller
@RequestMapping("/bendovi")
public class BendController {

    private final BendService bendService;

    public BendController(BendService bendService) {
        this.bendService = bendService;
    }

    /**
     * Spisak žanrova je potreban svakoj formi ovog kontrolera, pa se dodaje jednom.
     *
     * @return sve vrednosti žanra
     */
    @ModelAttribute("zanrovi")
    public Zanr[] zanrovi() {
        return Zanr.values();
    }

    /**
     * Ispisuje bendove, po potrebi samo one iz izabranog žanra.
     *
     * @param zanr izabrani žanr, izostaje kada se traže svi bendovi
     */
    @GetMapping
    public String lista(@RequestParam(name = "zanr", required = false) Zanr zanr, Model model) {
        model.addAttribute("bendovi", bendService.sviBendovi(zanr));
        model.addAttribute("izabraniZanr", zanr);
        return "bendovi/lista";
    }

    @GetMapping("/novi")
    public String noviBend(Model model) {
        model.addAttribute("bend", new Bend());
        return "bendovi/forma";
    }

    @GetMapping("/{id}/izmena")
    public String izmena(@PathVariable Long id, Model model) {
        model.addAttribute("bend", bendService.nadji(id));
        return "bendovi/forma";
    }

    /**
     * Prima podatke iz forme. Postojeci bend se prepoznaje po skrivenom polju sa oznakom.
     */
    @PostMapping
    public String sacuvaj(@Valid @ModelAttribute("bend") Bend bend,
                          BindingResult rezultat,
                          RedirectAttributes preusmerenje) {
        if (rezultat.hasErrors()) {
            return "bendovi/forma";
        }

        boolean nov = bend.getId() == null;
        try {
            bendService.sacuvaj(bend);
        } catch (PoslovnaGreska greska) {
            Greske.upisi(rezultat, greska);
            return "bendovi/forma";
        }

        preusmerenje.addFlashAttribute("poruka", nov
                ? "Bend \"" + bend.getNaziv() + "\" je prijavljen."
                : "Izmene na bendu \"" + bend.getNaziv() + "\" su sačuvane.");
        return "redirect:/bendovi";
    }

    @PostMapping("/{id}/brisanje")
    public String obrisi(@PathVariable Long id, RedirectAttributes preusmerenje) {
        try {
            bendService.obrisi(id);
            preusmerenje.addFlashAttribute("poruka", "Bend je obrisan.");
        } catch (PoslovnaGreska greska) {
            preusmerenje.addFlashAttribute("greska", greska.getMessage());
        }
        return "redirect:/bendovi";
    }
}
