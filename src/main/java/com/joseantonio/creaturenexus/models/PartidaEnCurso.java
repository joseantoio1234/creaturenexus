package com.joseantonio.creaturenexus.models;

import java.util.ArrayList;
import java.util.List;

public class PartidaEnCurso {

    private String alias;
    private String nombreMazoJugador;
    private String nombreMazoRival;
    private int rondas;                    
    private int rondaActual = 1;           
    private boolean terminada = false;

    // Cartas del jugador
    private final List<Carta> mano = new ArrayList<>();        
    private final List<Carta> porRepartir = new ArrayList<>();  
    private final List<Carta> descartes = new ArrayList<>();    

    // Cartas del ordenador que todavía no ha usado
    private final List<Carta> cartasRival = new ArrayList<>();

    // Marcador
    private int victoriasJugador = 0;
    private int victoriasRival = 0;
    private int empates = 0;
    private final List<String> resultadosRondas = new ArrayList<>();  
    private ResultadoRonda ultimaRonda;


    // VICTORIA, DERROTA o EMPATE (gana quien tenga más rondas ganadas)
    public String getResultadoFinal() {
        if (victoriasJugador > victoriasRival) return "VICTORIA";
        if (victoriasJugador < victoriasRival) return "DERROTA";
        return "EMPATE";
    }

    public String getNombreTipo() {
        if (rondas == 3) return "Corta";
        if (rondas == 5) return "Normal";
        return "Larga";
    }

    public String claseRonda(int numero) {
        if (numero <= resultadosRondas.size()) {
            String r = resultadosRondas.get(numero - 1);
            if (r.equals("GANADA")) return "ronda-ganada";
            if (r.equals("PERDIDA")) return "ronda-perdida";
            return "ronda-empate";
        }
        if (numero == rondaActual && !terminada) return "ronda-actual";
        return "";
    }

    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }

    public String getNombreMazoJugador() { return nombreMazoJugador; }
    public void setNombreMazoJugador(String nombreMazoJugador) { this.nombreMazoJugador = nombreMazoJugador; }

    public String getNombreMazoRival() { return nombreMazoRival; }
    public void setNombreMazoRival(String nombreMazoRival) { this.nombreMazoRival = nombreMazoRival; }

    public int getRondas() { return rondas; }
    public void setRondas(int rondas) { this.rondas = rondas; }

    public int getRondaActual() { return rondaActual; }
    public void setRondaActual(int rondaActual) { this.rondaActual = rondaActual; }

    public boolean isTerminada() { return terminada; }
    public void setTerminada(boolean terminada) { this.terminada = terminada; }

    public List<Carta> getMano() { return mano; }
    public List<Carta> getPorRepartir() { return porRepartir; }
    public List<Carta> getDescartes() { return descartes; }
    public List<Carta> getCartasRival() { return cartasRival; }

    public int getVictoriasJugador() { return victoriasJugador; }
    public void setVictoriasJugador(int victoriasJugador) { this.victoriasJugador = victoriasJugador; }

    public int getVictoriasRival() { return victoriasRival; }
    public void setVictoriasRival(int victoriasRival) { this.victoriasRival = victoriasRival; }

    public int getEmpates() { return empates; }
    public void setEmpates(int empates) { this.empates = empates; }

    public List<String> getResultadosRondas() { return resultadosRondas; }

    public ResultadoRonda getUltimaRonda() { return ultimaRonda; }
    public void setUltimaRonda(ResultadoRonda ultimaRonda) { this.ultimaRonda = ultimaRonda; }
}