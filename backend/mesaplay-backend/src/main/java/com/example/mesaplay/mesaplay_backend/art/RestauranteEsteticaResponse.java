package com.example.mesaplay.mesaplay_backend.art;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RestauranteEsteticaResponse {

    private String restauranteCodigo;
    private String palette;
    private String mood;
    private String referencias;
    private String negativePrompt;
    private String logoRules;
    private String estiloPrincipal;
}
