package com.example.mesaplay.mesaplay_backend.cartas;

import com.example.mesaplay.mesaplay_backend.common.ConflictException;
import com.example.mesaplay.mesaplay_backend.common.ResourceNotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartaService {

    private final CartaRepository cartaRepository;

    @Transactional
    public CartaResponse create(CartaCreateRequest request) {
        if (cartaRepository.existsByCodigo(request.getCodigo())) {
            throw new ConflictException("Ya existe una carta con codigo: " + request.getCodigo());
        }

        Carta carta = new Carta();
        carta.setCodigo(request.getCodigo().trim());
        carta.setNombre(request.getNombre().trim());
        carta.setDescripcionCorta(request.getDescripcionCorta().trim());
        carta.setLore(request.getLore());
        carta.setTipo(request.getTipo().trim());
        carta.setRareza(request.getRareza().trim());
        carta.setCosto(request.getCosto() == null ? 0 : request.getCosto());
        carta.setImagenUrl(request.getImagenUrl());
        carta.setTags(normalizeJsonArray(request.getTags()));
        carta.setStats(normalizeJsonObject(request.getStats()));
        carta.setEfectos(normalizeJsonArray(request.getEfectos()));
        carta.setActivo(request.getActivo() == null ? Boolean.TRUE : request.getActivo());

        Carta saved = cartaRepository.save(carta);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CartaResponse> list() {
        return cartaRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CartaResponse getById(Long id) {
        Carta carta = cartaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Carta no encontrada con id: " + id));
        return toResponse(carta);
    }

    @Transactional
    public CartaResponse update(Long id, CartaCreateRequest request) {
        Carta carta = cartaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Carta no encontrada con id: " + id));

        String codigo = request.getCodigo().trim();
        if (cartaRepository.existsByCodigoAndIdNot(codigo, id)) {
            throw new ConflictException("Ya existe una carta con codigo: " + codigo);
        }

        carta.setCodigo(codigo);
        carta.setNombre(request.getNombre().trim());
        carta.setDescripcionCorta(request.getDescripcionCorta().trim());
        carta.setLore(request.getLore());
        carta.setTipo(request.getTipo().trim());
        carta.setRareza(request.getRareza().trim());
        carta.setCosto(request.getCosto() == null ? 0 : request.getCosto());
        carta.setImagenUrl(request.getImagenUrl());
        carta.setTags(normalizeJsonArray(request.getTags()));
        carta.setStats(normalizeJsonObject(request.getStats()));
        carta.setEfectos(normalizeJsonArray(request.getEfectos()));
        carta.setActivo(request.getActivo() == null ? Boolean.TRUE : request.getActivo());

        Carta saved = cartaRepository.save(carta);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        Carta carta = cartaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Carta no encontrada con id: " + id));
        cartaRepository.delete(carta);
    }

    private CartaResponse toResponse(Carta carta) {
        return CartaResponse.builder()
                .id(carta.getId())
                .codigo(carta.getCodigo())
                .nombre(carta.getNombre())
                .descripcionCorta(carta.getDescripcionCorta())
                .tipo(carta.getTipo())
                .rareza(carta.getRareza())
                .costo(carta.getCosto())
                .imagenUrl(carta.getImagenUrl())
                .tags(carta.getTags())
                .stats(carta.getStats())
                .efectos(carta.getEfectos())
                .activo(carta.getActivo())
                .createdAt(carta.getCreatedAt())
                .build();
    }

    private String normalizeJsonArray(String value) {
        if (value == null || value.isBlank()) {
            return "[]";
        }
        return value;
    }

    private String normalizeJsonObject(String value) {
        if (value == null || value.isBlank()) {
            return "{}";
        }
        return value;
    }
}
