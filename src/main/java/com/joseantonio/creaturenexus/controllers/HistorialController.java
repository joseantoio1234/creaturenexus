package com.joseantonio.creaturenexus.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.joseantonio.creaturenexus.services.PartidaService;

@Controller
@RequestMapping("/historial")
public class HistorialController {

    private final PartidaService partidaService;

    public HistorialController(PartidaService partidaService) {
        this.partidaService = partidaService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) Integer tipo, Model model) {
        if (tipo != null && !partidaService.rondasValidas(tipo)) {
            tipo = null;
        }
        model.addAttribute("partidas", partidaService.listarHistorial(tipo));
        model.addAttribute("tipo", tipo);
        return "historial";
    }
}
