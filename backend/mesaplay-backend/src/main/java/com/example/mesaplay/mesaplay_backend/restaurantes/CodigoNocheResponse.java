package com.example.mesaplay.mesaplay_backend.restaurantes;

import java.time.LocalDate;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CodigoNocheResponse {

    private Long id;
    private String restauranteCodigo;
    private String codigo;
    private LocalDate fechaOperacion;
    private Boolean activo;
}
