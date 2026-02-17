package com.example.mesaplay.mesaplay_backend.art;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CartaImagenResponse {

    private Long id;
    private Long cartaId;
    private Integer version;
    private String mode;
    private String status;
    private String provider;
    private String promptCliente;
    private String promptFinal;
    private String revisedPrompt;
    private String imageUrl;
    private String svgSpecJson;
    private String errorMessage;
    private BigDecimal estimatedCostUsd;
    private LocalDateTime createdAt;
}
