package com.example.mesaplay.mesaplay_backend.leader;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CartaLiderResponse {

    private Long id;
    private String nombre;
    private String historia;
    private String restauranteCodigo;
    private String tipoCodigo;
    private String tipoNombre;
    private Integer puntosAtaque;
    private Integer puntosDefensa;
    private Integer puntosEnergia;
    private Integer puntosControl;
    private Integer puntosTotales;
    private Integer totalCartasSet;
}
