package com.example.mesaplay.mesaplay_backend.leader;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LiderSetCartaRepository extends JpaRepository<LiderSetCarta, Long> {

    long countByLiderId(Long liderId);

    boolean existsByLiderIdAndCartaId(Long liderId, Long cartaId);

    Optional<LiderSetCarta> findByLiderIdAndOrden(Long liderId, Integer orden);

    List<LiderSetCarta> findByLiderIdOrderByOrdenAsc(Long liderId);
}
