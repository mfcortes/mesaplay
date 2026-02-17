package com.example.mesaplay.mesaplay_backend.cartas;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CartaResponse {

    private Long id;
    private String codigo;
    private String nombre;
    private String descripcionCorta;
    private String tipo;
    private String rareza;
    private Integer costo;
    private String imagenUrl;
    private String tags;
    private String stats;
    private String efectos;
    private Boolean activo;
    private LocalDateTime createdAt;
}
