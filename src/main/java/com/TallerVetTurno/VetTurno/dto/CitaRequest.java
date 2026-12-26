package com.TallerVetTurno.VetTurno.dto;



import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CitaRequest(
        @NotNull LocalDateTime fechaHora,
        @NotBlank String motivo,
        @NotNull Long mascotaId,
        @NotNull Long veterinarioId
) {
}
