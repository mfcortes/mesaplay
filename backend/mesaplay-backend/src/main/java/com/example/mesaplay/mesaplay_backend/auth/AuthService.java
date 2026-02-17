package com.example.mesaplay.mesaplay_backend.auth;

import com.example.mesaplay.mesaplay_backend.common.ConflictException;
import com.example.mesaplay.mesaplay_backend.common.ResourceNotFoundException;
import com.example.mesaplay.mesaplay_backend.common.UnauthorizedException;
import com.example.mesaplay.mesaplay_backend.restaurantes.Restaurante;
import com.example.mesaplay.mesaplay_backend.restaurantes.RestauranteCodigoNoche;
import com.example.mesaplay.mesaplay_backend.restaurantes.RestauranteCodigoNocheRepository;
import com.example.mesaplay.mesaplay_backend.restaurantes.RestauranteRepository;
import com.example.mesaplay.mesaplay_backend.restaurantes.UsuarioAccesoRestaurante;
import com.example.mesaplay.mesaplay_backend.restaurantes.UsuarioAccesoRestauranteRepository;
import com.example.mesaplay.mesaplay_backend.security.JwtService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioCuentaRepository usuarioCuentaRepository;
    private final MazoRepository mazoRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final RestauranteRepository restauranteRepository;
    private final RestauranteCodigoNocheRepository restauranteCodigoNocheRepository;
    private final UsuarioAccesoRestauranteRepository usuarioAccesoRestauranteRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (usuarioCuentaRepository.existsByEmail(email)) {
            throw new ConflictException("Ya existe una cuenta con email: " + email);
        }

        Restaurante restaurante = findRestauranteActivo(request.getRestauranteCodigo());
        RestauranteCodigoNoche codigoNoche = validateCodigoNoche(restaurante, request.getCodigoNoche());

        UsuarioCuenta usuario = new UsuarioCuenta();
        usuario.setNombre(request.getNombre().trim());
        usuario.setEmail(email);
        usuario.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        UsuarioCuenta savedUser = usuarioCuentaRepository.save(usuario);

        Mazo mazo = new Mazo();
        mazo.setUsuario(savedUser);
        mazo.setNombre("Mazo Inicial");
        Mazo savedMazo = mazoRepository.save(mazo);

        ensureAccesoRestaurante(savedUser, restaurante, codigoNoche);
        return buildAuthResponse(savedUser, restaurante, savedMazo);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        UsuarioCuenta user = usuarioCuentaRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Credenciales invalidas"));

        if (!Boolean.TRUE.equals(user.getActivo()) || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Credenciales invalidas");
        }

        Restaurante restaurante = findRestauranteActivo(request.getRestauranteCodigo());
        RestauranteCodigoNoche codigoNoche = validateCodigoNoche(restaurante, request.getCodigoNoche());
        ensureAccesoRestaurante(user, restaurante, codigoNoche);

        Mazo mazo = mazoRepository.findByUsuarioIdAndActivoTrueOrderByIdAsc(user.getId())
                .stream()
                .findFirst()
                .orElseGet(() -> createDefaultMazo(user));

        return buildAuthResponse(user, restaurante, mazo);
    }

    @Transactional
    public ForgotPasswordResponse forgotPassword(ForgotPasswordRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        UsuarioCuenta user = usuarioCuentaRepository.findByEmail(email).orElse(null);
        if (user == null || !Boolean.TRUE.equals(user.getActivo())) {
            return ForgotPasswordResponse.builder()
                    .message("Si el correo existe, se genero una solicitud de recuperacion.")
                    .build();
        }

        PasswordResetToken token = new PasswordResetToken();
        token.setUsuario(user);
        token.setToken(UUID.randomUUID().toString());
        token.setExpiresAt(LocalDateTime.now().plusMinutes(30));
        PasswordResetToken saved = passwordResetTokenRepository.save(token);

        return ForgotPasswordResponse.builder()
                .message("Solicitud de recuperacion creada (entorno desarrollo).")
                .resetTokenPreview(saved.getToken())
                .build();
    }

    private Restaurante findRestauranteActivo(String restauranteCodigo) {
        String code = restauranteCodigo.trim().toUpperCase();
        return restauranteRepository.findByCodigoAndActivoTrue(code)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurante no encontrado con codigo: " + code));
    }

    private RestauranteCodigoNoche validateCodigoNoche(Restaurante restaurante, String codigoNoche) {
        String normalized = codigoNoche.trim().toUpperCase();
        return restauranteCodigoNocheRepository.findByRestauranteIdAndCodigoAndFechaOperacionAndActivoTrue(
                        restaurante.getId(), normalized, LocalDate.now())
                .orElseThrow(() -> new UnauthorizedException("Codigo de acceso nocturno invalido para hoy"));
    }

    private void ensureAccesoRestaurante(UsuarioCuenta user, Restaurante restaurante, RestauranteCodigoNoche codigoNoche) {
        LocalDate hoy = LocalDate.now();
        boolean exists = usuarioAccesoRestauranteRepository
                .findByUsuarioIdAndRestauranteIdAndFechaOperacion(user.getId(), restaurante.getId(), hoy)
                .isPresent();
        if (exists) {
            return;
        }

        UsuarioAccesoRestaurante acceso = new UsuarioAccesoRestaurante();
        acceso.setUsuario(user);
        acceso.setRestaurante(restaurante);
        acceso.setCodigoNoche(codigoNoche);
        acceso.setFechaOperacion(hoy);
        usuarioAccesoRestauranteRepository.save(acceso);
    }

    private Mazo createDefaultMazo(UsuarioCuenta user) {
        Mazo mazo = new Mazo();
        mazo.setUsuario(user);
        mazo.setNombre("Mazo Inicial");
        return mazoRepository.save(mazo);
    }

    private AuthResponse buildAuthResponse(UsuarioCuenta user, Restaurante restaurante, Mazo mazo) {
        String token = jwtService.generateToken(user, restaurante, mazo);
        return AuthResponse.builder()
                .usuarioId(user.getId())
                .nombre(user.getNombre())
                .email(user.getEmail())
                .restauranteCodigo(restaurante.getCodigo())
                .restauranteNombre(restaurante.getNombre())
                .mazoId(mazo.getId())
                .mazoNombre(mazo.getNombre())
                .sessionToken(token)
                .build();
    }
}
