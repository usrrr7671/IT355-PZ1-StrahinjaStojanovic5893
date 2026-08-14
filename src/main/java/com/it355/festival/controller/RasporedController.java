package com.it355.festival.controller;

import com.it355.festival.model.Bina;
import com.it355.festival.service.BinaService;
import com.it355.festival.service.PregledService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Kontroler stranice sa celim rasporedom festivala.
 */
@Controller
@RequestMapping("/raspored")
public class RasporedController {

    private final PregledService pregledService;
    private final BinaService binaService;

    public RasporedController(PregledService pregledService, BinaService binaService) {
        this.pregledService = pregledService;
        this.binaService = binaService;
    }

    /**
     * Prikazuje raspored, po potrebi sužen na jednu binu.
     *
     * @param binaId oznaka izabrane bine, izostaje kada se traži ceo raspored
     */
    @GetMapping
    public String raspored(@RequestParam(name = "bina", required = false) Long binaId, Model model) {
        Bina izabrana = binaId == null ? null : binaService.nadji(binaId);

        model.addAttribute("bine", binaService.sveBine());
        model.addAttribute("izabranaBina", izabrana);
        model.addAttribute("raspored", pregledService.rasporedPoDanima(binaId));
        return "raspored";
    }
}
