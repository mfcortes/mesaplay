package com.example.mesaplay.mesaplay_backend.leader;

import java.time.LocalDate;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DuplaLiderResponse {

    private LocalDate fechaOperacion;
    private Long liderAId;
    private String liderANombre;
    private Long liderBId;
    private String liderBNombre;
}
