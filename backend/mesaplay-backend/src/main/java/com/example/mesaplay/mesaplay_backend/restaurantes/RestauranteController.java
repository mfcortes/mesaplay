package com.example.mesaplay.mesaplay_backend.restaurantes;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/restaurantes")
@RequiredArgsConstructor
public class RestauranteController {

    private final RestauranteService restauranteService;

    @GetMapping
    public ResponseEntity<List<RestauranteResponse>> listActivos() {
        return ResponseEntity.ok(restauranteService.listActivos());
    }

    @PostMapping("/{codigoRestaurante}/codigos-noche")
    public ResponseEntity<CodigoNocheResponse> createCodigoNoche(
            @PathVariable String codigoRestaurante,
            @Valid @RequestBody CreateCodigoNocheRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(restauranteService.createCodigoNoche(codigoRestaurante, request));
    }
}
