package com.joseantonio.creaturenexus.models;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

@Entity
@Table(name = "mazos")
public class Mazo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, length = 20)
    private String codigo;

    @Column(nullable = false, length = 50)
    private String nombre;

    @Column(nullable = false)
    private boolean predefinido;

    @ManyToMany
    @JoinTable(
        name = "mazo_carta",
        joinColumns = @JoinColumn(name = "mazo_id"),
        inverseJoinColumns = @JoinColumn(name = "carta_id"))
    @OrderBy("nombre")
    private Set<Carta> cartas = new HashSet<>();

    public Mazo() { }

    public int getCosteTotal() {
        int total = 0;
        for (Carta carta : cartas) {
            total += carta.getCoste();
        }
        return total;
    }

    public int contarTipo(String nombreTipo) {
        int cantidad = 0;
        for (Carta carta : cartas) {
            if (carta.getTipo().getNombre().equals(nombreTipo)) {
                cantidad++;
            }
        }
        return cantidad;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public boolean isPredefinido() { return predefinido; }
    public void setPredefinido(boolean predefinido) { this.predefinido = predefinido; }

    public Set<Carta> getCartas() { return cartas; }
    public void setCartas(Set<Carta> cartas) { this.cartas = cartas; }

    @Override
    public String toString() {
        return "Mazo{id=" + id + ", nombre='" + nombre + "'}";
    }
}