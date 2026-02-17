package com.example.mesaplay.mesaplay_backend.leader;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LiderSetCartaAddRequest {

    @NotNull
    private Long cartaId;

    @NotNull
    @Min(1)
    @Max(10)
    private Integer orden;
}
