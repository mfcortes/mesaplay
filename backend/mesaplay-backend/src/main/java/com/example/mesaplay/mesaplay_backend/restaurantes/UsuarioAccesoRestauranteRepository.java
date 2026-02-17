package com.example.mesaplay.mesaplay_backend.restaurantes;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioAccesoRestauranteRepository extends JpaRepository<UsuarioAccesoRestaurante, Long> {

    Optional<UsuarioAccesoRestaurante> findByUsuarioIdAndRestauranteIdAndFechaOperacion(
            Long usuarioId, Long restauranteId, LocalDate fechaOperacion);
}
