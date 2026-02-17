package com.example.mesaplay.mesaplay_backend.auth;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioCuentaRepository extends JpaRepository<UsuarioCuenta, Long> {

    boolean existsByEmail(String email);

    Optional<UsuarioCuenta> findByEmail(String email);
}
