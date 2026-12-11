package com.joseantonio.creaturenexus.controllers;

import java.util.List;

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

import com.joseantonio.creaturenexus.models.Carta;
import com.joseantonio.creaturenexus.models.CartaForm;
import com.joseantonio.creaturenexus.services.CartaService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/cartas")
public class CartaController {

    private final CartaService cartaService;

    public CartaController(CartaService cartaService) {
        this.cartaService = cartaService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String tipo, Model model) {
        List<Carta> cartas = cartaService.listar(tipo);
        model.addAttribute("cartas", cartas);
        model.addAttribute("tipo", tipo);
        model.addAttribute("total", cartaService.contarTodas());
        model.addAttribute("idsEnUso", cartaService.idsEnUso(cartas));
        return "cartas";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("cartaForm", new CartaForm());   
        prepararFormulario(model, null);
        return "formulario-carta";
    }

    @PostMapping("/nueva")
    public String crear(@Valid @ModelAttribute("cartaForm") CartaForm form,
                        BindingResult resultado,
                        Model model,
                        RedirectAttributes redirect) {
        validarExtra(form, null, resultado);
        if (resultado.hasErrors()) {
            prepararFormulario(model, null);
            return "formulario-carta";          
        }
        cartaService.crear(form);
        redirect.addFlashAttribute("mensaje", "Criatura «" + form.getNombre().trim() + "» creada correctamente");
        return "redirect:/cartas";              
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        Carta carta = cartaService.buscar(id);
        if (cartaService.estaEnUso(id)) {       
            redirect.addFlashAttribute("error", "«" + carta.getNombre() + "» está en un mazo y no se puede modificar");
            return "redirect:/cartas";
        }
        model.addAttribute("cartaForm", cartaService.crearFormulario(carta));
        prepararFormulario(model, carta);
        return "formulario-carta";
    }

    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id,
        @Valid @ModelAttribute("cartaForm") CartaForm form,
        BindingResult resultado,
        Model model,
        RedirectAttributes redirect) {
        Carta carta = cartaService.buscar(id);
        if (cartaService.estaEnUso(id)) {        
            redirect.addFlashAttribute("error", "«" + carta.getNombre() + "» está en un mazo y no se puede modificar");
            return "redirect:/cartas";
        }
        validarExtra(form, id, resultado);
        if (resultado.hasErrors()) {
            prepararFormulario(model, carta);
            return "formulario-carta";
        }
        cartaService.actualizar(id, form);
        redirect.addFlashAttribute("mensaje", "Criatura «" + form.getNombre().trim() + "» actualizada correctamente");
        return "redirect:/cartas";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        Carta carta = cartaService.buscar(id);
        if (cartaService.estaEnUso(id)) {
            redirect.addFlashAttribute("error", "«" + carta.getNombre() + "» está en un mazo y no se puede eliminar");
        } else {
            cartaService.eliminar(id);
            redirect.addFlashAttribute("mensaje", "Criatura «" + carta.getNombre() + "» eliminada");
        }
        return "redirect:/cartas";
    }


    private void prepararFormulario(Model model, Carta carta) {
        model.addAttribute("tipos", cartaService.listarTipos());
        model.addAttribute("carta", carta);   
        if (carta == null) {
            model.addAttribute("titulo", "Nueva criatura");
            model.addAttribute("accion", "/cartas/nueva");
        } else {
            model.addAttribute("titulo", "Editar criatura");
            model.addAttribute("accion", "/cartas/" + carta.getId() + "/editar");
        }
    }

    private void validarExtra(CartaForm form, Long id, BindingResult resultado) {
        if (cartaService.existeNombre(form.getNombre(), id)) {
            resultado.rejectValue("nombre", "nombre.duplicado", "Ya existe una criatura con ese nombre");
        }
        String errorImagen = cartaService.validarImagen(form.getImagenArchivo());
        if (errorImagen != null) {
            resultado.rejectValue("imagenArchivo", "imagen.invalida", errorImagen);
        }
    }
}