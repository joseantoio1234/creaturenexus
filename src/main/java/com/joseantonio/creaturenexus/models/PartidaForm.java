package com.joseantonio.creaturenexus.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class PartidaForm {

    @NotBlank(message = "Indica un alias")
    @Size(max = 30, message = "El alias no puede tener más de 30 caracteres")
    private String alias;

    @NotNull(message = "Elige uno de tus mazos")
    private Long mazoId;

    @NotNull(message = "Selecciona 3, 5 o 7 rondas")
    private Integer rondas = 5;            

    public PartidaForm() { }

    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }

    public Long getMazoId() { return mazoId; }
    public void setMazoId(Long mazoId) { this.mazoId = mazoId; }

    public Integer getRondas() { return rondas; }
    public void setRondas(Integer rondas) { this.rondas = rondas; }
}