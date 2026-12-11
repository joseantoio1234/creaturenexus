package com.joseantonio.creaturenexus.models;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class MazoForm {

    @NotBlank(message = "Indica un nombre para el mazo")
    @Size(max = 50, message = "El nombre no puede tener más de 50 caracteres")
    private String nombre;

    private List<Long> cartaIds = new ArrayList<>();

    public MazoForm() { }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public List<Long> getCartaIds() { return cartaIds; }
    public void setCartaIds(List<Long> cartaIds) { this.cartaIds = cartaIds; }
}