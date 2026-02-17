package com.example.mesaplay.mesaplay_backend.leader;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoCartaRestauranteRepository extends JpaRepository<TipoCartaRestaurante, Long> {

    List<TipoCartaRestaurante> findByRestauranteIdAndActivoTrueOrderByNombreAsc(Long restauranteId);

    Optional<TipoCartaRestaurante> findByRestauranteIdAndCodigoAndActivoTrue(Long restauranteId, String codigo);
}
