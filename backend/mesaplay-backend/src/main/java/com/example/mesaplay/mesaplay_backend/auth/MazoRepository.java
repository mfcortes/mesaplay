package com.example.mesaplay.mesaplay_backend.auth;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MazoRepository extends JpaRepository<Mazo, Long> {

    List<Mazo> findByUsuarioIdAndActivoTrueOrderByIdAsc(Long usuarioId);
}
