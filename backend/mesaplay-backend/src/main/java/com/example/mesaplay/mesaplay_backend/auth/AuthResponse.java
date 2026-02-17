package com.example.mesaplay.mesaplay_backend.auth;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthResponse {

    private Long usuarioId;
    private String nombre;
    private String email;
    private String restauranteCodigo;
    private String restauranteNombre;
    private Long mazoId;
    private String mazoNombre;
    private String sessionToken;
}
