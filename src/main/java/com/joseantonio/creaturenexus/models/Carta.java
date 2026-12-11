package com.joseantonio.creaturenexus.models;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "cartas")
public class Carta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, length = 5)
    private String codigo;

    @Column(nullable = false, unique = true, length = 50)
    private String nombre;

    @ManyToOne
    @JoinColumn(name = "tipo_id", nullable = false)
    private Tipo tipo;

    @Column(nullable = false)
    private Integer ataque;

    @Column(nullable = false)
    private Integer defensa;

    @Column(nullable = false)
    private String imagen;

    public Carta() { }

    public int getCoste() {
        return ataque + defensa;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Tipo getTipo() { return tipo; }
    public void setTipo(Tipo tipo) { this.tipo = tipo; }

    public Integer getAtaque() { return ataque; }
    public void setAtaque(Integer ataque) { this.ataque = ataque; }

    public Integer getDefensa() { return defensa; }
    public void setDefensa(Integer defensa) { this.defensa = defensa; }

    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Carta otra)) return false;
        return Objects.equals(nombre, otra.getNombre());
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombre);
    }

    @Override
    public String toString() {
        return "Carta{id=" + id + ", nombre='" + nombre + "'}";
    }
}