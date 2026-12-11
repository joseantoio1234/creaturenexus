package com.joseantonio.creaturenexus.models;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CartaForm {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 50, message = "El nombre no puede tener más de 50 caracteres")
    private String nombre;

    @NotNull(message = "Selecciona un elemento")
    private Long tipoId;

    @NotNull(message = "El ataque es obligatorio")
    @Min(value = 1, message = "El ataque debe estar entre 1 y 10")
    @Max(value = 10, message = "El ataque debe estar entre 1 y 10")
    private Integer ataque;

    @NotNull(message = "La defensa es obligatoria")
    @Min(value = 1, message = "La defensa debe estar entre 1 y 10")
    @Max(value = 10, message = "La defensa debe estar entre 1 y 10")
    private Integer defensa;

    private MultipartFile imagenArchivo;

    public CartaForm() { }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Long getTipoId() { return tipoId; }
    public void setTipoId(Long tipoId) { this.tipoId = tipoId; }

    public Integer getAtaque() { return ataque; }
    public void setAtaque(Integer ataque) { this.ataque = ataque; }

    public Integer getDefensa() { return defensa; }
    public void setDefensa(Integer defensa) { this.defensa = defensa; }

    public MultipartFile getImagenArchivo() { return imagenArchivo; }
    public void setImagenArchivo(MultipartFile imagenArchivo) { this.imagenArchivo = imagenArchivo; }
}