package com.example.mesaplay.mesaplay_backend.leader;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TipoCartaResponse {

    private Long id;
    private String restauranteCodigo;
    private String codigo;
    private String nombre;
    private String descripcion;
}
