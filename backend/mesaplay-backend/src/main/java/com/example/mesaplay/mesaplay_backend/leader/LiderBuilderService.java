package com.example.mesaplay.mesaplay_backend.leader;

import com.example.mesaplay.mesaplay_backend.auth.CurrentUserService;
import com.example.mesaplay.mesaplay_backend.auth.UsuarioCuenta;
import com.example.mesaplay.mesaplay_backend.cartas.Carta;
import com.example.mesaplay.mesaplay_backend.cartas.CartaRepository;
import com.example.mesaplay.mesaplay_backend.common.ConflictException;
import com.example.mesaplay.mesaplay_backend.common.ResourceNotFoundException;
import com.example.mesaplay.mesaplay_backend.common.UnauthorizedException;
import com.example.mesaplay.mesaplay_backend.restaurantes.Restaurante;
import com.example.mesaplay.mesaplay_backend.restaurantes.RestauranteRepository;
import com.example.mesaplay.mesaplay_backend.restaurantes.UsuarioAccesoRestauranteRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LiderBuilderService {

    private static final int PUNTOS_TOTALES_REGLA = 10;
    private static final int MAX_CARTAS_SET = 10;

    private final CurrentUserService currentUserService;
    private final RestauranteRepository restauranteRepository;
    private final UsuarioAccesoRestauranteRepository usuarioAccesoRestauranteRepository;
    private final TipoCartaRestauranteRepository tipoCartaRestauranteRepository;
    private final CartaLiderRepository cartaLiderRepository;
    private final CartaRepository cartaRepository;
    private final LiderSetCartaRepository liderSetCartaRepository;
    private final DuplaLiderActivaRepository duplaLiderActivaRepository;

    @Transactional(readOnly = true)
    public List<TipoCartaResponse> listTiposByRestaurante(String restauranteCodigo) {
        Restaurante restaurante = getRestauranteActivo(restauranteCodigo);
        return tipoCartaRestauranteRepository.findByRestauranteIdAndActivoTrueOrderByNombreAsc(restaurante.getId())
                .stream()
                .map(this::toTipoResponse)
                .toList();
    }

    @Transactional
    public TipoCartaResponse createTipoByRestaurante(String restauranteCodigo, TipoCartaRequest request) {
        UsuarioCuenta user = currentUserService.getCurrentUser();
        Restaurante restaurante = getRestauranteActivo(restauranteCodigo);
        ensureAccesoHoy(user.getId(), restaurante.getId());

        String codigo = request.getCodigo().trim().toUpperCase();
        boolean exists = tipoCartaRestauranteRepository
                .findByRestauranteIdAndCodigoAndActivoTrue(restaurante.getId(), codigo)
                .isPresent();
        if (exists) {
            throw new ConflictException("El tipo ya existe para este restaurante: " + codigo);
        }

        TipoCartaRestaurante tipo = new TipoCartaRestaurante();
        tipo.setRestaurante(restaurante);
        tipo.setCodigo(codigo);
        tipo.setNombre(request.getNombre().trim());
        tipo.setDescripcion(request.getDescripcion());
        tipo.setActivo(true);
        return toTipoResponse(tipoCartaRestauranteRepository.save(tipo));
    }

    @Transactional
    public CartaLiderResponse createLider(CartaLiderCreateRequest request) {
        UsuarioCuenta user = currentUserService.getCurrentUser();
        Restaurante restaurante = getRestauranteActivo(request.getRestauranteCodigo());
        ensureAccesoHoy(user.getId(), restaurante.getId());

        TipoCartaRestaurante tipo = tipoCartaRestauranteRepository
                .findByRestauranteIdAndCodigoAndActivoTrue(restaurante.getId(), request.getTipoCodigo().trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de carta no encontrado para el restaurante"));

        int ataque = valueOrZero(request.getPuntosAtaque());
        int defensa = valueOrZero(request.getPuntosDefensa());
        int energia = valueOrZero(request.getPuntosEnergia());
        int control = valueOrZero(request.getPuntosControl());
        int total = ataque + defensa + energia + control;
        if (total != PUNTOS_TOTALES_REGLA) {
            throw new ConflictException("La distribucion de puntos debe sumar exactamente 10");
        }

        CartaLider lider = new CartaLider();
        lider.setUsuario(user);
        lider.setRestaurante(restaurante);
        lider.setTipo(tipo);
        lider.setNombre(request.getNombre().trim());
        lider.setHistoria(request.getHistoria());
        lider.setPuntosAtaque(ataque);
        lider.setPuntosDefensa(defensa);
        lider.setPuntosEnergia(energia);
        lider.setPuntosControl(control);
        lider.setActivo(true);

        CartaLider saved = cartaLiderRepository.save(lider);
        return toLiderResponse(saved, 0L);
    }

    @Transactional(readOnly = true)
    public List<CartaLiderResponse> listMyLideres() {
        UsuarioCuenta user = currentUserService.getCurrentUser();
        return cartaLiderRepository.findByUsuarioIdAndActivoTrueOrderByIdAsc(user.getId()).stream()
                .map(l -> toLiderResponse(l, liderSetCartaRepository.countByLiderId(l.getId())))
                .toList();
    }

    @Transactional
    public LiderSetCartaResponse addCartaToSet(Long liderId, LiderSetCartaAddRequest request) {
        UsuarioCuenta user = currentUserService.getCurrentUser();
        CartaLider lider = cartaLiderRepository.findByIdAndUsuarioIdAndActivoTrue(liderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Lider no encontrado"));
        ensureAccesoHoy(user.getId(), lider.getRestaurante().getId());

        long current = liderSetCartaRepository.countByLiderId(liderId);
        if (current >= MAX_CARTAS_SET) {
            throw new ConflictException("Cada lider puede tener maximo 10 cartas en su set");
        }

        if (liderSetCartaRepository.existsByLiderIdAndCartaId(liderId, request.getCartaId())) {
            throw new ConflictException("La carta ya esta en el set del lider");
        }

        if (liderSetCartaRepository.findByLiderIdAndOrden(liderId, request.getOrden()).isPresent()) {
            throw new ConflictException("Ya existe una carta en ese orden dentro del set");
        }

        Carta carta = cartaRepository.findById(request.getCartaId())
                .orElseThrow(() -> new ResourceNotFoundException("Carta base no encontrada con id: " + request.getCartaId()));

        LiderSetCarta item = new LiderSetCarta();
        item.setLider(lider);
        item.setCarta(carta);
        item.setOrden(request.getOrden());
        LiderSetCarta saved = liderSetCartaRepository.save(item);

        return LiderSetCartaResponse.builder()
                .id(saved.getId())
                .cartaId(carta.getId())
                .cartaCodigo(carta.getCodigo())
                .cartaNombre(carta.getNombre())
                .orden(saved.getOrden())
                .build();
    }

    @Transactional(readOnly = true)
    public List<LiderSetCartaResponse> listSet(Long liderId) {
        UsuarioCuenta user = currentUserService.getCurrentUser();
        CartaLider lider = cartaLiderRepository.findByIdAndUsuarioIdAndActivoTrue(liderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Lider no encontrado"));

        return liderSetCartaRepository.findByLiderIdOrderByOrdenAsc(lider.getId()).stream()
                .map(item -> LiderSetCartaResponse.builder()
                        .id(item.getId())
                        .cartaId(item.getCarta().getId())
                        .cartaCodigo(item.getCarta().getCodigo())
                        .cartaNombre(item.getCarta().getNombre())
                        .orden(item.getOrden())
                        .build())
                .toList();
    }

    @Transactional
    public DuplaLiderResponse selectDupla(SelectDuplaLiderRequest request) {
        UsuarioCuenta user = currentUserService.getCurrentUser();
        if (request.getLiderAId().equals(request.getLiderBId())) {
            throw new ConflictException("Debes seleccionar dos lideres distintos");
        }

        CartaLider liderA = cartaLiderRepository.findByIdAndUsuarioIdAndActivoTrue(request.getLiderAId(), user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Lider A no encontrado"));
        CartaLider liderB = cartaLiderRepository.findByIdAndUsuarioIdAndActivoTrue(request.getLiderBId(), user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Lider B no encontrado"));

        if (!liderA.getRestaurante().getId().equals(liderB.getRestaurante().getId())) {
            throw new ConflictException("La dupla debe pertenecer al mismo restaurante");
        }

        LocalDate hoy = LocalDate.now();
        ensureAccesoHoy(user.getId(), liderA.getRestaurante().getId());

        DuplaLiderActiva activa = duplaLiderActivaRepository.findByUsuarioIdAndFechaOperacionAndActivoTrue(user.getId(), hoy)
                .orElseGet(DuplaLiderActiva::new);

        activa.setUsuario(user);
        activa.setLiderA(liderA);
        activa.setLiderB(liderB);
        activa.setFechaOperacion(hoy);
        activa.setActivo(true);
        DuplaLiderActiva saved = duplaLiderActivaRepository.save(activa);

        return toDuplaResponse(saved);
    }

    @Transactional(readOnly = true)
    public DuplaLiderResponse getDuplaHoy() {
        UsuarioCuenta user = currentUserService.getCurrentUser();
        DuplaLiderActiva activa = duplaLiderActivaRepository.findByUsuarioIdAndFechaOperacionAndActivoTrue(user.getId(), LocalDate.now())
                .orElseThrow(() -> new ResourceNotFoundException("No hay dupla activa para hoy"));
        return toDuplaResponse(activa);
    }

    private Restaurante getRestauranteActivo(String codigo) {
        return restauranteRepository.findByCodigoAndActivoTrue(codigo.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurante no encontrado con codigo: " + codigo));
    }

    private void ensureAccesoHoy(Long usuarioId, Long restauranteId) {
        boolean hasAccess = usuarioAccesoRestauranteRepository
                .findByUsuarioIdAndRestauranteIdAndFechaOperacion(usuarioId, restauranteId, LocalDate.now())
                .isPresent();
        if (!hasAccess) {
            throw new UnauthorizedException("No tienes acceso vigente para este restaurante en la fecha actual");
        }
    }

    private TipoCartaResponse toTipoResponse(TipoCartaRestaurante tipo) {
        return TipoCartaResponse.builder()
                .id(tipo.getId())
                .restauranteCodigo(tipo.getRestaurante().getCodigo())
                .codigo(tipo.getCodigo())
                .nombre(tipo.getNombre())
                .descripcion(tipo.getDescripcion())
                .build();
    }

    private CartaLiderResponse toLiderResponse(CartaLider l, Long totalSet) {
        int total = valueOrZero(l.getPuntosAtaque()) + valueOrZero(l.getPuntosDefensa())
                + valueOrZero(l.getPuntosEnergia()) + valueOrZero(l.getPuntosControl());
        return CartaLiderResponse.builder()
                .id(l.getId())
                .nombre(l.getNombre())
                .historia(l.getHistoria())
                .restauranteCodigo(l.getRestaurante().getCodigo())
                .tipoCodigo(l.getTipo().getCodigo())
                .tipoNombre(l.getTipo().getNombre())
                .puntosAtaque(l.getPuntosAtaque())
                .puntosDefensa(l.getPuntosDefensa())
                .puntosEnergia(l.getPuntosEnergia())
                .puntosControl(l.getPuntosControl())
                .puntosTotales(total)
                .totalCartasSet(totalSet.intValue())
                .build();
    }

    private DuplaLiderResponse toDuplaResponse(DuplaLiderActiva dupla) {
        return DuplaLiderResponse.builder()
                .fechaOperacion(dupla.getFechaOperacion())
                .liderAId(dupla.getLiderA().getId())
                .liderANombre(dupla.getLiderA().getNombre())
                .liderBId(dupla.getLiderB().getId())
                .liderBNombre(dupla.getLiderB().getNombre())
                .build();
    }

    private int valueOrZero(Integer value) {
        return value == null ? 0 : value;
    }
}
