package com.example.mesaplay.mesaplay_backend.leader;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartaLiderCreateRequest {

    @NotBlank
    private String restauranteCodigo;

    @NotBlank
    private String tipoCodigo;

    @NotBlank
    private String nombre;

    private String historia;

    @Min(0)
    private Integer puntosAtaque;

    @Min(0)
    private Integer puntosDefensa;

    @Min(0)
    private Integer puntosEnergia;

    @Min(0)
    private Integer puntosControl;
}
