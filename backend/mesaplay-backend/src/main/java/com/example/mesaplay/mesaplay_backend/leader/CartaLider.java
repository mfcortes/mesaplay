package com.example.mesaplay.mesaplay_backend.leader;

import com.example.mesaplay.mesaplay_backend.auth.UsuarioCuenta;
import com.example.mesaplay.mesaplay_backend.restaurantes.Restaurante;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "cartas_lider")
public class CartaLider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private UsuarioCuenta usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurante_id", nullable = false)
    private Restaurante restaurante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tipo_id", nullable = false)
    private TipoCartaRestaurante tipo;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 2000)
    private String historia;

    @Column(name = "puntos_ataque", nullable = false)
    private Integer puntosAtaque = 0;

    @Column(name = "puntos_defensa", nullable = false)
    private Integer puntosDefensa = 0;

    @Column(name = "puntos_energia", nullable = false)
    private Integer puntosEnergia = 0;

    @Column(name = "puntos_control", nullable = false)
    private Integer puntosControl = 0;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
