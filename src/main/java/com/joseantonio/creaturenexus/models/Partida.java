package com.joseantonio.creaturenexus.models;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "partidas")
public class Partida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false, length = 30)
    private String alias;

    @Column(name = "mazo_jugador", nullable = false, length = 50)
    private String mazoJugador;

    @Column(name = "mazo_rival", nullable = false, length = 50)
    private String mazoRival;

    @Column(nullable = false)
    private Integer rondas;            

    @Column(name = "victorias_jugador", nullable = false)
    private Integer victoriasJugador;

    @Column(name = "victorias_rival", nullable = false)
    private Integer victoriasRival;

    @Column(nullable = false)
    private Integer empates;

    @Column(nullable = false, length = 10)
    private String resultado;          

    public Partida() { }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }

    public String getMazoJugador() { return mazoJugador; }
    public void setMazoJugador(String mazoJugador) { this.mazoJugador = mazoJugador; }

    public String getMazoRival() { return mazoRival; }
    public void setMazoRival(String mazoRival) { this.mazoRival = mazoRival; }

    public Integer getRondas() { return rondas; }
    public void setRondas(Integer rondas) { this.rondas = rondas; }

    public Integer getVictoriasJugador() { return victoriasJugador; }
    public void setVictoriasJugador(Integer victoriasJugador) { this.victoriasJugador = victoriasJugador; }

    public Integer getVictoriasRival() { return victoriasRival; }
    public void setVictoriasRival(Integer victoriasRival) { this.victoriasRival = victoriasRival; }

    public Integer getEmpates() { return empates; }
    public void setEmpates(Integer empates) { this.empates = empates; }

    public String getResultado() { return resultado; }
    public void setResultado(String resultado) { this.resultado = resultado; }
}