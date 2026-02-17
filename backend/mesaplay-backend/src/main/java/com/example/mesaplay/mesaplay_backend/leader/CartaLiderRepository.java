package com.example.mesaplay.mesaplay_backend.leader;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartaLiderRepository extends JpaRepository<CartaLider, Long> {

    List<CartaLider> findByUsuarioIdAndActivoTrueOrderByIdAsc(Long usuarioId);

    Optional<CartaLider> findByIdAndUsuarioIdAndActivoTrue(Long id, Long usuarioId);
}
