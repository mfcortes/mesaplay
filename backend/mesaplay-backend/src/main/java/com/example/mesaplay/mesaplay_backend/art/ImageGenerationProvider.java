package com.example.mesaplay.mesaplay_backend.art;

public interface ImageGenerationProvider {

    ImageGenerationResult generate(String finalPrompt, String mode);

    String providerName();
}
