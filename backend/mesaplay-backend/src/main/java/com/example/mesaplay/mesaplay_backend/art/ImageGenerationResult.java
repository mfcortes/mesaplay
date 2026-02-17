package com.example.mesaplay.mesaplay_backend.art;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ImageGenerationResult {

    private String imageUrl;
    private String revisedPrompt;
    private String svgSpecJson;
    private BigDecimal estimatedCostUsd;
}
