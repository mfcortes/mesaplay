package com.example.mesaplay.mesaplay_backend.auth;

import com.example.mesaplay.mesaplay_backend.common.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UsuarioCuentaRepository usuarioCuentaRepository;

    public UsuarioCuenta getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new UnauthorizedException("Sesion no valida");
        }
        String email = authentication.getName().trim().toLowerCase();
        return usuarioCuentaRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Usuario autenticado no encontrado"));
    }
}
