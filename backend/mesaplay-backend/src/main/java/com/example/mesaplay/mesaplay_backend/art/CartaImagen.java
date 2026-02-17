package com.example.mesaplay.mesaplay_backend.art;

import com.example.mesaplay.mesaplay_backend.cartas.Carta;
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
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "carta_imagenes")
public class CartaImagen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "carta_id", nullable = false)
    private Carta carta;

    @Column(nullable = false)
    private Integer version;

    @Column(nullable = false, length = 40)
    private String mode;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(nullable = false, length = 40)
    private String provider;

    @Column(name = "prompt_base", length = 2000)
    private String promptBase;

    @Column(name = "prompt_cliente", length = 2000)
    private String promptCliente;

    @Column(name = "prompt_final", length = 4000)
    private String promptFinal;

    @Column(name = "revised_prompt", length = 4000)
    private String revisedPrompt;

    @Column(name = "image_url", length = 1000)
    private String imageUrl;

    @Column(name = "svg_spec_json", columnDefinition = "TEXT")
    private String svgSpecJson;

    @Column(name = "error_message", length = 1200)
    private String errorMessage;

    @Column(name = "estimated_cost_usd", precision = 10, scale = 4)
    private BigDecimal estimatedCostUsd;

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
