package com.example.mesaplay.mesaplay_backend.art;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HybridImageGenerationProvider implements ImageGenerationProvider {

    private final ObjectMapper objectMapper;

    @Value("${app.art.provider:mock}")
    private String configuredProvider;

    @Value("${app.art.openai.api-key:}")
    private String openAiApiKey;

    @Value("${app.art.openai.model:gpt-image-1}")
    private String openAiModel;

    @Override
    public ImageGenerationResult generate(String finalPrompt, String mode) {
        boolean useOpenAi = "openai".equalsIgnoreCase(configuredProvider) && openAiApiKey != null && !openAiApiKey.isBlank();
        if (!useOpenAi) {
            return generateMock(finalPrompt, mode);
        }
        try {
            return generateWithOpenAi(finalPrompt, mode);
        } catch (Exception ex) {
            return ImageGenerationResult.builder()
                    .imageUrl("https://dummyimage.com/768x1024/1f3042/faf5e8.png&text=Art+Fallback")
                    .revisedPrompt(finalPrompt)
                    .svgSpecJson(buildSvgSpecJson(finalPrompt, mode))
                    .estimatedCostUsd(new BigDecimal("0.0000"))
                    .build();
        }
    }

    @Override
    public String providerName() {
        boolean useOpenAi = "openai".equalsIgnoreCase(configuredProvider) && openAiApiKey != null && !openAiApiKey.isBlank();
        return useOpenAi ? "OPENAI" : "MOCK";
    }

    private ImageGenerationResult generateMock(String finalPrompt, String mode) {
        return ImageGenerationResult.builder()
                .imageUrl("https://dummyimage.com/768x1024/203347/f2ead7.png&text=MESAPLAY+" + UUID.randomUUID().toString().substring(0, 8))
                .revisedPrompt(finalPrompt)
                .svgSpecJson(buildSvgSpecJson(finalPrompt, mode))
                .estimatedCostUsd(new BigDecimal("0.0000"))
                .build();
    }

    private ImageGenerationResult generateWithOpenAi(String finalPrompt, String mode) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20))
                .build();

        Map<String, Object> body = new HashMap<>();
        body.put("model", openAiModel);
        body.put("prompt", finalPrompt);
        body.put("size", "1024x1024");

        String bodyJson = objectMapper.writeValueAsString(body);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.openai.com/v1/images/generations"))
                .timeout(Duration.ofSeconds(60))
                .header("Authorization", "Bearer " + openAiApiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(bodyJson))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("OpenAI image generation failed with status " + response.statusCode());
        }

        JsonNode root = objectMapper.readTree(response.body());
        JsonNode first = root.path("data").isArray() && root.path("data").size() > 0 ? root.path("data").get(0) : null;
        String url = first != null && !first.path("url").isMissingNode() ? first.path("url").asText(null) : null;
        String revised = first != null && !first.path("revised_prompt").isMissingNode()
                ? first.path("revised_prompt").asText(finalPrompt)
                : finalPrompt;

        if (url == null || url.isBlank()) {
            throw new IOException("OpenAI response did not include image url");
        }

        return ImageGenerationResult.builder()
                .imageUrl(url)
                .revisedPrompt(revised)
                .svgSpecJson(buildSvgSpecJson(revised, mode))
                .estimatedCostUsd(new BigDecimal("0.0400"))
                .build();
    }

    private String buildSvgSpecJson(String prompt, String mode) {
        return "{"
                + "\"mode\":\"" + sanitize(mode) + "\","
                + "\"layout\":\"minimal-card-v1\","
                + "\"promptRef\":\"" + sanitize(prompt) + "\""
                + "}";
    }

    private String sanitize(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\"", "'");
    }
}
