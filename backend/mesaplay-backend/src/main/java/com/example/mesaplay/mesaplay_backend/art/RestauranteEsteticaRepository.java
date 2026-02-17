package com.example.mesaplay.mesaplay_backend.art;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestauranteEsteticaRepository extends JpaRepository<RestauranteEstetica, Long> {

    Optional<RestauranteEstetica> findByRestauranteId(Long restauranteId);
}
