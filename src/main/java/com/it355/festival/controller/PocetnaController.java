package com.it355.festival.controller;

import com.it355.festival.service.PregledService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Kontroler početne stranice.
 *
 * <p>Kontroler ne sadrži poslovnu logiku — samo traži od servisnog sloja pripremljene
 * podatke, stavlja ih u model i bira šablon koji će ih prikazati.</p>
 */
@Controller
public class PocetnaController {

    private final PregledService pregledService;

    public PocetnaController(PregledService pregledService) {
        this.pregledService = pregledService;
    }

    @GetMapping("/")
    public String pocetna(Model model) {
        model.addAttribute("raspored", pregledService.rasporedPoDanima());
        return "pocetna";
    }
}
