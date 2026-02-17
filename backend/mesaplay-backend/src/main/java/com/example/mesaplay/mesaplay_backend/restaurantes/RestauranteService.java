package com.example.mesaplay.mesaplay_backend.restaurantes;

import com.example.mesaplay.mesaplay_backend.common.ConflictException;
import com.example.mesaplay.mesaplay_backend.common.ResourceNotFoundException;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RestauranteService {

    private final RestauranteRepository restauranteRepository;
    private final RestauranteCodigoNocheRepository restauranteCodigoNocheRepository;

    @Transactional(readOnly = true)
    public List<RestauranteResponse> listActivos() {
        return restauranteRepository.findAll().stream()
                .filter(r -> Boolean.TRUE.equals(r.getActivo()))
                .map(r -> RestauranteResponse.builder()
                        .id(r.getId())
                        .codigo(r.getCodigo())
                        .nombre(r.getNombre())
                        .build())
                .toList();
    }

    @Transactional
    public CodigoNocheResponse createCodigoNoche(String restauranteCodigo, CreateCodigoNocheRequest request) {
        Restaurante restaurante = restauranteRepository.findByCodigoAndActivoTrue(restauranteCodigo.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurante no encontrado con codigo: " + restauranteCodigo));

        LocalDate fecha = request.getFechaOperacion() == null ? LocalDate.now() : request.getFechaOperacion();
        String codigo = request.getCodigo().trim().toUpperCase();

        boolean exists = restauranteCodigoNocheRepository
                .findByRestauranteIdAndCodigoAndFechaOperacionAndActivoTrue(restaurante.getId(), codigo, fecha)
                .isPresent();
        if (exists) {
            throw new ConflictException("Ese codigo ya existe para el restaurante en la fecha solicitada");
        }

        RestauranteCodigoNoche nuevo = new RestauranteCodigoNoche();
        nuevo.setRestaurante(restaurante);
        nuevo.setCodigo(codigo);
        nuevo.setFechaOperacion(fecha);
        nuevo.setActivo(true);
        RestauranteCodigoNoche saved = restauranteCodigoNocheRepository.save(nuevo);

        return CodigoNocheResponse.builder()
                .id(saved.getId())
                .restauranteCodigo(restaurante.getCodigo())
                .codigo(saved.getCodigo())
                .fechaOperacion(saved.getFechaOperacion())
                .activo(saved.getActivo())
                .build();
    }
}
