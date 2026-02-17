package com.example.mesaplay.mesaplay_backend.leader;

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
@RequestMapping
@RequiredArgsConstructor
public class LiderBuilderController {

    private final LiderBuilderService liderBuilderService;

    @GetMapping("/restaurantes/{codigoRestaurante}/tipos-carta")
    public ResponseEntity<List<TipoCartaResponse>> listTipos(@PathVariable String codigoRestaurante) {
        return ResponseEntity.ok(liderBuilderService.listTiposByRestaurante(codigoRestaurante));
    }

    @PostMapping("/restaurantes/{codigoRestaurante}/tipos-carta")
    public ResponseEntity<TipoCartaResponse> createTipo(
            @PathVariable String codigoRestaurante,
            @Valid @RequestBody TipoCartaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(liderBuilderService.createTipoByRestaurante(codigoRestaurante, request));
    }

    @PostMapping("/leaders")
    public ResponseEntity<CartaLiderResponse> createLider(@Valid @RequestBody CartaLiderCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(liderBuilderService.createLider(request));
    }

    @GetMapping("/leaders/mine")
    public ResponseEntity<List<CartaLiderResponse>> myLideres() {
        return ResponseEntity.ok(liderBuilderService.listMyLideres());
    }

    @PostMapping("/leaders/{liderId}/set")
    public ResponseEntity<LiderSetCartaResponse> addToSet(
            @PathVariable Long liderId,
            @Valid @RequestBody LiderSetCartaAddRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(liderBuilderService.addCartaToSet(liderId, request));
    }

    @GetMapping("/leaders/{liderId}/set")
    public ResponseEntity<List<LiderSetCartaResponse>> listSet(@PathVariable Long liderId) {
        return ResponseEntity.ok(liderBuilderService.listSet(liderId));
    }

    @PostMapping("/leaders/active-duo")
    public ResponseEntity<DuplaLiderResponse> selectDupla(@Valid @RequestBody SelectDuplaLiderRequest request) {
        return ResponseEntity.ok(liderBuilderService.selectDupla(request));
    }

    @GetMapping("/leaders/active-duo")
    public ResponseEntity<DuplaLiderResponse> getDuplaHoy() {
        return ResponseEntity.ok(liderBuilderService.getDuplaHoy());
    }
}
