package com.example.mesaplay.mesaplay_backend.art;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CartaImagenRepository extends JpaRepository<CartaImagen, Long> {

    List<CartaImagen> findByCartaIdOrderByVersionDesc(Long cartaId);

    Optional<CartaImagen> findTopByCartaIdOrderByVersionDesc(Long cartaId);

    @Query("select coalesce(max(ci.version), 0) from CartaImagen ci where ci.carta.id = :cartaId")
    Integer findMaxVersionByCartaId(Long cartaId);
}
