package com.example.mesaplay.mesaplay_backend.restaurantes;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestauranteCodigoNocheRepository extends JpaRepository<RestauranteCodigoNoche, Long> {

    Optional<RestauranteCodigoNoche> findByRestauranteIdAndCodigoAndFechaOperacionAndActivoTrue(
            Long restauranteId, String codigo, LocalDate fechaOperacion);
}
