package com.joseantonio.creaturenexus.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    @GetMapping("/")
    public String inicio() {
        return "inicio";   
    }

    @GetMapping("/reglas")
    public String reglas() {
        return "reglas";   
    }
}