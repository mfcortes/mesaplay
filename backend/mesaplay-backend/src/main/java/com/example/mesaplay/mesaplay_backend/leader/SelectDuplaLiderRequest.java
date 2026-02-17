package com.example.mesaplay.mesaplay_backend.leader;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SelectDuplaLiderRequest {

    @NotNull
    private Long liderAId;

    @NotNull
    private Long liderBId;
}
