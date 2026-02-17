package com.example.mesaplay.mesaplay_backend.art;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GenerateCartaImagenRequest {

    @NotBlank
    private String restauranteCodigo;

    private String promptCliente;

    private String mode = "RASTER_MVP";
}
