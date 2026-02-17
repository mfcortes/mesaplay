package com.example.mesaplay.mesaplay_backend.leader;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LiderSetCartaResponse {

    private Long id;
    private Long cartaId;
    private String cartaCodigo;
    private String cartaNombre;
    private Integer orden;
}
