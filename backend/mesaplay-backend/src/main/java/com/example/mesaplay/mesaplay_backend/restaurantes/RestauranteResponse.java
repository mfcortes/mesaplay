package com.example.mesaplay.mesaplay_backend.restaurantes;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RestauranteResponse {

    private Long id;
    private String codigo;
    private String nombre;
}
