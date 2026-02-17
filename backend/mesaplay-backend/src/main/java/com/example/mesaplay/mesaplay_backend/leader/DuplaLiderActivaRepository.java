package com.example.mesaplay.mesaplay_backend.leader;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DuplaLiderActivaRepository extends JpaRepository<DuplaLiderActiva, Long> {

    Optional<DuplaLiderActiva> findByUsuarioIdAndFechaOperacionAndActivoTrue(Long usuarioId, LocalDate fechaOperacion);
}
