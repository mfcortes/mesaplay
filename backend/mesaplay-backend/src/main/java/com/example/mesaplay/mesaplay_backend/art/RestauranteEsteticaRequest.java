package com.example.mesaplay.mesaplay_backend.art;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RestauranteEsteticaRequest {

    private String palette;
    private String mood;
    private String referencias;
    private String negativePrompt;
    private String logoRules;
    private String estiloPrincipal;
}
