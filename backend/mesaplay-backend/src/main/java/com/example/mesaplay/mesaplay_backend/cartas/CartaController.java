package com.example.mesaplay.mesaplay_backend.cartas;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cartas")
@RequiredArgsConstructor
public class CartaController {

    private final CartaService cartaService;

    @PostMapping
    public ResponseEntity<CartaResponse> create(@Valid @RequestBody CartaCreateRequest request) {
        CartaResponse response = cartaService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<CartaResponse>> list() {
        return ResponseEntity.ok(cartaService.list());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CartaResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(cartaService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CartaResponse> update(@PathVariable Long id, @Valid @RequestBody CartaCreateRequest request) {
        return ResponseEntity.ok(cartaService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        cartaService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
