package com.example.mesaplay.mesaplay_backend.art;

import com.example.mesaplay.mesaplay_backend.auth.CurrentUserService;
import com.example.mesaplay.mesaplay_backend.auth.UsuarioCuenta;
import com.example.mesaplay.mesaplay_backend.cartas.Carta;
import com.example.mesaplay.mesaplay_backend.cartas.CartaRepository;
import com.example.mesaplay.mesaplay_backend.common.ResourceNotFoundException;
import com.example.mesaplay.mesaplay_backend.common.UnauthorizedException;
import com.example.mesaplay.mesaplay_backend.restaurantes.Restaurante;
import com.example.mesaplay.mesaplay_backend.restaurantes.RestauranteRepository;
import com.example.mesaplay.mesaplay_backend.restaurantes.UsuarioAccesoRestauranteRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartaArtService {

    private final CurrentUserService currentUserService;
    private final CartaRepository cartaRepository;
    private final RestauranteRepository restauranteRepository;
    private final UsuarioAccesoRestauranteRepository usuarioAccesoRestauranteRepository;
    private final RestauranteEsteticaRepository restauranteEsteticaRepository;
    private final CartaImagenRepository cartaImagenRepository;
    private final ImageGenerationProvider imageGenerationProvider;

    @Transactional
    public CartaImagenResponse generate(Long cartaId, GenerateCartaImagenRequest request) {
        UsuarioCuenta user = currentUserService.getCurrentUser();
        Carta carta = cartaRepository.findById(cartaId)
                .orElseThrow(() -> new ResourceNotFoundException("Carta no encontrada con id: " + cartaId));
        Restaurante restaurante = restauranteRepository.findByCodigoAndActivoTrue(request.getRestauranteCodigo().trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurante no encontrado con codigo: " + request.getRestauranteCodigo()));

        ensureAccess(user.getId(), restaurante.getId());
        RestauranteEstetica estetica = restauranteEsteticaRepository.findByRestauranteId(restaurante.getId())
                .orElseGet(() -> createDefaultEstetica(restaurante));

        Integer maxVersion = cartaImagenRepository.findMaxVersionByCartaId(cartaId);
        int nextVersion = (maxVersion == null ? 0 : maxVersion) + 1;
        String mode = normalizeMode(request.getMode());

        String promptBase = buildPromptBase(carta, restaurante, estetica, mode);
        String promptCliente = request.getPromptCliente() == null ? "" : request.getPromptCliente().trim();
        String promptFinal = promptCliente.isBlank() ? promptBase : promptBase + " Client intent: " + promptCliente;

        CartaImagen row = new CartaImagen();
        row.setCarta(carta);
        row.setVersion(nextVersion);
        row.setMode(mode);
        row.setStatus("PENDING");
        row.setProvider(imageGenerationProvider.providerName());
        row.setPromptBase(promptBase);
        row.setPromptCliente(promptCliente);
        row.setPromptFinal(promptFinal);
        row = cartaImagenRepository.save(row);

        try {
            ImageGenerationResult result = imageGenerationProvider.generate(promptFinal, mode);
            row.setStatus("READY");
            row.setImageUrl(result.getImageUrl());
            row.setRevisedPrompt(result.getRevisedPrompt());
            row.setSvgSpecJson(result.getSvgSpecJson());
            row.setEstimatedCostUsd(result.getEstimatedCostUsd());
        } catch (Exception ex) {
            row.setStatus("FAILED");
            row.setErrorMessage(ex.getMessage());
        }
        return toResponse(cartaImagenRepository.save(row));
    }

    @Transactional(readOnly = true)
    public List<CartaImagenResponse> history(Long cartaId) {
        currentUserService.getCurrentUser();
        cartaRepository.findById(cartaId)
                .orElseThrow(() -> new ResourceNotFoundException("Carta no encontrada con id: " + cartaId));
        return cartaImagenRepository.findByCartaIdOrderByVersionDesc(cartaId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RestauranteEsteticaResponse getEstetica(String restauranteCodigo) {
        currentUserService.getCurrentUser();
        Restaurante restaurante = restauranteRepository.findByCodigoAndActivoTrue(restauranteCodigo.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurante no encontrado con codigo: " + restauranteCodigo));
        RestauranteEstetica estetica = restauranteEsteticaRepository.findByRestauranteId(restaurante.getId())
                .orElseGet(() -> defaultEstetica(restaurante));
        return toResponse(estetica);
    }

    @Transactional
    public RestauranteEsteticaResponse upsertEstetica(String restauranteCodigo, RestauranteEsteticaRequest request) {
        UsuarioCuenta user = currentUserService.getCurrentUser();
        Restaurante restaurante = restauranteRepository.findByCodigoAndActivoTrue(restauranteCodigo.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurante no encontrado con codigo: " + restauranteCodigo));
        ensureAccess(user.getId(), restaurante.getId());

        RestauranteEstetica estetica = restauranteEsteticaRepository.findByRestauranteId(restaurante.getId())
                .orElseGet(() -> createDefaultEstetica(restaurante));

        estetica.setPalette(request.getPalette());
        estetica.setMood(request.getMood());
        estetica.setReferencias(request.getReferencias());
        estetica.setNegativePrompt(request.getNegativePrompt());
        estetica.setLogoRules(request.getLogoRules());
        estetica.setEstiloPrincipal(request.getEstiloPrincipal());

        return toResponse(restauranteEsteticaRepository.save(estetica));
    }

    private void ensureAccess(Long userId, Long restauranteId) {
        boolean hasAccess = usuarioAccesoRestauranteRepository
                .findByUsuarioIdAndRestauranteIdAndFechaOperacion(userId, restauranteId, LocalDate.now())
                .isPresent();
        if (!hasAccess) {
            throw new UnauthorizedException("No tienes acceso vigente para este restaurante en la fecha actual");
        }
    }

    private RestauranteEstetica createDefaultEstetica(Restaurante restaurante) {
        RestauranteEstetica e = defaultEstetica(restaurante);
        return restauranteEsteticaRepository.save(e);
    }

    private RestauranteEstetica defaultEstetica(Restaurante restaurante) {
        RestauranteEstetica e = new RestauranteEstetica();
        e.setRestaurante(restaurante);
        e.setPalette("amber, smoke-blue, brass");
        e.setMood("minimalista elegante de bar nocturno");
        e.setReferencias("luces tenues, madera oscura, neones suaves");
        e.setNegativePrompt("realismo fotografico extremo, texto ilegible, marcas de agua");
        e.setLogoRules("evitar logos reales; usar simbolos abstractos");
        e.setEstiloPrincipal("minimal-vector-card");
        return e;
    }

    private String buildPromptBase(Carta carta, Restaurante restaurante, RestauranteEstetica est, String mode) {
        return "Create " + mode + " card art for game MESAPLAY. "
                + "Card code: " + carta.getCodigo() + ". "
                + "Card name: " + carta.getNombre() + ". "
                + "Short description: " + carta.getDescripcionCorta() + ". "
                + "Type: " + carta.getTipo() + ", rarity: " + carta.getRareza() + ". "
                + "Restaurant style for " + restaurante.getNombre() + ": "
                + "palette [" + safe(est.getPalette()) + "], mood [" + safe(est.getMood()) + "], references ["
                + safe(est.getReferencias()) + "], main style [" + safe(est.getEstiloPrincipal()) + "]. "
                + "Negative prompt: " + safe(est.getNegativePrompt()) + ". "
                + "Logo constraints: " + safe(est.getLogoRules()) + ".";
    }

    private String normalizeMode(String mode) {
        if (mode == null) {
            return "RASTER_MVP";
        }
        String m = mode.trim().toUpperCase();
        return switch (m) {
            case "RASTER_MVP", "SVG_SPEC_V1" -> m;
            default -> "RASTER_MVP";
        };
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private CartaImagenResponse toResponse(CartaImagen row) {
        return CartaImagenResponse.builder()
                .id(row.getId())
                .cartaId(row.getCarta().getId())
                .version(row.getVersion())
                .mode(row.getMode())
                .status(row.getStatus())
                .provider(row.getProvider())
                .promptCliente(row.getPromptCliente())
                .promptFinal(row.getPromptFinal())
                .revisedPrompt(row.getRevisedPrompt())
                .imageUrl(row.getImageUrl())
                .svgSpecJson(row.getSvgSpecJson())
                .errorMessage(row.getErrorMessage())
                .estimatedCostUsd(row.getEstimatedCostUsd())
                .createdAt(row.getCreatedAt())
                .build();
    }

    private RestauranteEsteticaResponse toResponse(RestauranteEstetica e) {
        return RestauranteEsteticaResponse.builder()
                .restauranteCodigo(e.getRestaurante().getCodigo())
                .palette(e.getPalette())
                .mood(e.getMood())
                .referencias(e.getReferencias())
                .negativePrompt(e.getNegativePrompt())
                .logoRules(e.getLogoRules())
                .estiloPrincipal(e.getEstiloPrincipal())
                .build();
    }
}
