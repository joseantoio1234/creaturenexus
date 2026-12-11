package com.joseantonio.creaturenexus.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.joseantonio.creaturenexus.models.PartidaEnCurso;
import com.joseantonio.creaturenexus.models.PartidaForm;
import com.joseantonio.creaturenexus.services.PartidaService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/partida")
public class PartidaController {

    private static final String SESION = "partida";

    private final PartidaService partidaService;

    public PartidaController(PartidaService partidaService) {
        this.partidaService = partidaService;
    }

    @GetMapping("/nueva")
    public String nueva(Model model, HttpSession session) {
        model.addAttribute("partidaForm", new PartidaForm());
        model.addAttribute("mazos", partidaService.listarMazosJugador());
        PartidaEnCurso actual = (PartidaEnCurso) session.getAttribute(SESION);
        model.addAttribute("hayPartida", actual != null && !actual.isTerminada());
        return "nueva-partida";
    }

    @PostMapping("/nueva")
    public String empezar(@Valid @ModelAttribute("partidaForm") PartidaForm form,
        BindingResult resultado,
        Model model,
        HttpSession session) {
        if (form.getRondas() != null && !partidaService.rondasValidas(form.getRondas())) {
            resultado.rejectValue("rondas", "rondas.invalidas", "Selecciona 3, 5 o 7 rondas");
        }
        if (form.getMazoId() != null && !partidaService.esMazoDelJugador(form.getMazoId())) {
            resultado.rejectValue("mazoId", "mazo.invalido", "Elige uno de tus mazos");
        }
        if (resultado.hasErrors()) {
            model.addAttribute("mazos", partidaService.listarMazosJugador());
            model.addAttribute("hayPartida", false);
            return "nueva-partida";
        }
        PartidaEnCurso partida = partidaService.iniciar(form.getAlias(), form.getMazoId(), form.getRondas());
        session.setAttribute(SESION, partida);       
        return "redirect:/partida/combate";
    }

    @GetMapping("/combate")
    public String combate(HttpSession session, Model model) {
        PartidaEnCurso partida = (PartidaEnCurso) session.getAttribute(SESION);
        if (partida == null) {
            return "redirect:/partida/nueva";
        }
        if (partida.isTerminada()) {
            return "redirect:/partida/resultado";
        }
        model.addAttribute("partida", partida);
        return "combate";
    }

    @PostMapping("/jugar")
    public String jugar(@RequestParam Long cartaId,
                        @RequestParam int ronda,
                        HttpSession session,
                        RedirectAttributes redirect) {
        PartidaEnCurso partida = (PartidaEnCurso) session.getAttribute(SESION);
        if (partida == null) {
            return "redirect:/partida/nueva";
        }
        try {
            partidaService.jugarRonda(partida, cartaId, ronda);
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        if (partida.isTerminada()) {
            return "redirect:/partida/resultado";
        }
        return "redirect:/partida/combate";
    }

    @GetMapping("/resultado")
    public String resultado(HttpSession session, Model model) {
        PartidaEnCurso partida = (PartidaEnCurso) session.getAttribute(SESION);
        if (partida == null || !partida.isTerminada()) {
            return "redirect:/partida/combate";
        }
        model.addAttribute("partida", partida);
        return "resultado";
    }

    @PostMapping("/abandonar")
    public String abandonar(HttpSession session, RedirectAttributes redirect) {
        session.removeAttribute(SESION);             
        redirect.addFlashAttribute("mensaje", "Has abandonado la partida. No se guardará en el historial.");
        return "redirect:/partida/nueva";
    }
}