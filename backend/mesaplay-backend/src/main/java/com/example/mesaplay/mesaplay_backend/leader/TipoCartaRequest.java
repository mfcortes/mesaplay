package com.example.mesaplay.mesaplay_backend.leader;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TipoCartaRequest {

    @NotBlank
    private String codigo;

    @NotBlank
    private String nombre;

    private String descripcion;
}
