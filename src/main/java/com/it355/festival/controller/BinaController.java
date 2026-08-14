package com.it355.festival.controller;

import com.it355.festival.model.Bina;
import com.it355.festival.service.BinaService;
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

/**
 * Kontroler za rad sa binama.
 */
@Controller
@RequestMapping("/bine")
public class BinaController {

    private final BinaService binaService;

    public BinaController(BinaService binaService) {
        this.binaService = binaService;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("bine", binaService.sveBine());
        return "bine/lista";
    }

    @GetMapping("/nova")
    public String novaBina(Model model) {
        model.addAttribute("bina", new Bina());
        return "bine/forma";
    }

    @GetMapping("/{id}/izmena")
    public String izmena(@PathVariable Long id, Model model) {
        model.addAttribute("bina", binaService.nadji(id));
        return "bine/forma";
    }

    @PostMapping
    public String sacuvaj(@Valid @ModelAttribute("bina") Bina bina,
                          BindingResult rezultat,
                          RedirectAttributes preusmerenje) {
        if (rezultat.hasErrors()) {
            return "bine/forma";
        }

        boolean nova = bina.getId() == null;
        try {
            binaService.sacuvaj(bina);
        } catch (PoslovnaGreska greska) {
            Greske.upisi(rezultat, greska);
            return "bine/forma";
        }

        preusmerenje.addFlashAttribute("poruka", nova
                ? "Bina \"" + bina.getNaziv() + "\" je dodata."
                : "Izmene na bini \"" + bina.getNaziv() + "\" su sačuvane.");
        return "redirect:/bine";
    }

    @PostMapping("/{id}/brisanje")
    public String obrisi(@PathVariable Long id, RedirectAttributes preusmerenje) {
        try {
            binaService.obrisi(id);
            preusmerenje.addFlashAttribute("poruka", "Bina je obrisana.");
        } catch (PoslovnaGreska greska) {
            preusmerenje.addFlashAttribute("greska", greska.getMessage());
        }
        return "redirect:/bine";
    }
}
