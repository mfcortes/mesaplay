package com.example.mesaplay.mesaplay_backend.cartas;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartaCreateRequest {

    @NotBlank
    private String codigo;

    @NotBlank
    private String nombre;

    @NotBlank
    private String descripcionCorta;

    private String lore;

    @NotBlank
    private String tipo;

    @NotBlank
    private String rareza;

    @Min(0)
    private Integer costo = 0;

    private String imagenUrl;

    private String tags;

    private String stats;

    private String efectos;

    private Boolean activo = true;
}
