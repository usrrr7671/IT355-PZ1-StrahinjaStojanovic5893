package com.it355.festival.controller;

import com.it355.festival.service.PregledService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Kontroler početne stranice.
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
