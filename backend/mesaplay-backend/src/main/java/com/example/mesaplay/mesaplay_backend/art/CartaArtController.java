package com.example.mesaplay.mesaplay_backend.art;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class CartaArtController {

    private final CartaArtService cartaArtService;

    @PostMapping("/cartas/{id}/imagenes/generar")
    public ResponseEntity<CartaImagenResponse> generate(
            @PathVariable Long id,
            @Valid @RequestBody GenerateCartaImagenRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cartaArtService.generate(id, request));
    }

    @GetMapping("/cartas/{id}/imagenes")
    public ResponseEntity<List<CartaImagenResponse>> history(@PathVariable Long id) {
        return ResponseEntity.ok(cartaArtService.history(id));
    }

    @GetMapping("/restaurantes/{codigoRestaurante}/estetica")
    public ResponseEntity<RestauranteEsteticaResponse> getEstetica(@PathVariable String codigoRestaurante) {
        return ResponseEntity.ok(cartaArtService.getEstetica(codigoRestaurante));
    }

    @PutMapping("/restaurantes/{codigoRestaurante}/estetica")
    public ResponseEntity<RestauranteEsteticaResponse> upsertEstetica(
            @PathVariable String codigoRestaurante,
            @RequestBody RestauranteEsteticaRequest request) {
        return ResponseEntity.ok(cartaArtService.upsertEstetica(codigoRestaurante, request));
    }
}
