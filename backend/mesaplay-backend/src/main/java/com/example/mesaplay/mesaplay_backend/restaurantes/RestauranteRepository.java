package com.example.mesaplay.mesaplay_backend.restaurantes;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestauranteRepository extends JpaRepository<Restaurante, Long> {

    Optional<Restaurante> findByCodigoAndActivoTrue(String codigo);
}
