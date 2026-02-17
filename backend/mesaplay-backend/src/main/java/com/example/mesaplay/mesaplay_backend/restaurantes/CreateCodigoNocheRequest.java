package com.example.mesaplay.mesaplay_backend.restaurantes;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

@Getter
@Setter
public class CreateCodigoNocheRequest {

    @NotBlank
    private String codigo;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaOperacion;
}
