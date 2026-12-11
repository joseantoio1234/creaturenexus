package com.joseantonio.creaturenexus.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.joseantonio.creaturenexus.models.Mazo;
import com.joseantonio.creaturenexus.models.MazoForm;
import com.joseantonio.creaturenexus.services.MazoService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/mazos")
public class MazoController {

    private final MazoService mazoService;

    public MazoController(MazoService mazoService) {
        this.mazoService = mazoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("personales", mazoService.listarPersonales());
        model.addAttribute("predefinidos", mazoService.listarPredefinidos());
        return "mazos";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("mazoForm", new MazoForm());
        prepararFormulario(model, null);
        return "formulario-mazo";
    }

    @PostMapping("/nuevo")
    public String crear(@Valid @ModelAttribute("mazoForm") MazoForm form,
                        BindingResult resultado,
                        Model model,
                        RedirectAttributes redirect) {
        validarReglas(form, resultado);
        if (resultado.hasErrors()) {
            prepararFormulario(model, null);
            return "formulario-mazo";        
        }
        mazoService.crear(form);
        redirect.addFlashAttribute("mensaje", "Mazo «" + form.getNombre().trim() + "» creado correctamente");
        return "redirect:/mazos";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        Mazo mazo = mazoService.buscar(id);
        if (mazo.isPredefinido()) {           
            redirect.addFlashAttribute("error", "Los mazos del ordenador no se pueden modificar");
            return "redirect:/mazos";
        }
        model.addAttribute("mazoForm", mazoService.crearFormulario(mazo));
        prepararFormulario(model, mazo);
        return "formulario-mazo";
    }

    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id,
        @Valid @ModelAttribute("mazoForm") MazoForm form,
        BindingResult resultado,
        Model model,
        RedirectAttributes redirect) {
        Mazo mazo = mazoService.buscar(id);
        if (mazo.isPredefinido()) {           
            redirect.addFlashAttribute("error", "Los mazos del ordenador no se pueden modificar");
            return "redirect:/mazos";
        }
        validarReglas(form, resultado);
        if (resultado.hasErrors()) {
            prepararFormulario(model, mazo);
            return "formulario-mazo";
        }
        mazoService.actualizar(id, form);
        redirect.addFlashAttribute("mensaje", "Mazo «" + form.getNombre().trim() + "» actualizado correctamente");
        return "redirect:/mazos";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        Mazo mazo = mazoService.buscar(id);
        if (mazo.isPredefinido()) {
            redirect.addFlashAttribute("error", "Los mazos del ordenador no se pueden eliminar");
        } else {
            mazoService.eliminar(id);
            redirect.addFlashAttribute("mensaje", "Mazo «" + mazo.getNombre() + "» eliminado");
        }
        return "redirect:/mazos";
    }

    private void prepararFormulario(Model model, Mazo mazo) {
        model.addAttribute("cartas", mazoService.listarCartasDisponibles());
        if (mazo == null) {
            model.addAttribute("titulo", "Nuevo mazo");
            model.addAttribute("accion", "/mazos/nuevo");
        } else {
            model.addAttribute("titulo", "Editar mazo");
            model.addAttribute("accion", "/mazos/" + mazo.getId() + "/editar");
        }
    }

    private void validarReglas(MazoForm form, BindingResult resultado) {
        for (String error : mazoService.validar(form)) {
            resultado.rejectValue("cartaIds", "mazo.invalido", error);
        }
    }
}