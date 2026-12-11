package com.joseantonio.creaturenexus.models;

import java.util.List;

public class ResultadoRonda {

    private final int numero;              
    private final Carta cartaJugador;
    private final Carta cartaRival;
    private final String resultado;        
    private final List<String> explicacion;

    public ResultadoRonda(int numero, Carta cartaJugador, Carta cartaRival,
        String resultado, List<String> explicacion) {
        this.numero = numero;
        this.cartaJugador = cartaJugador;
        this.cartaRival = cartaRival;
        this.resultado = resultado;
        this.explicacion = explicacion;
    }

    public int getNumero() { return numero; }
    public Carta getCartaJugador() { return cartaJugador; }
    public Carta getCartaRival() { return cartaRival; }
    public String getResultado() { return resultado; }
    public List<String> getExplicacion() { return explicacion; }

    public String getTexto() {
        if (resultado.equals("GANADA")) return "Ganada";
        if (resultado.equals("PERDIDA")) return "Perdida";
        return "Empate";
    }

    public String getClaseEtiqueta() {
        if (resultado.equals("GANADA")) return "etiqueta-victoria";
        if (resultado.equals("PERDIDA")) return "etiqueta-derrota";
        return "etiqueta-empate";
    }
}