package com.TallerVetTurno.VetTurno.dto;



import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CitaRequest(
        @NotNull(message = "La fecha y hora son obligatorias")
        @Future(message = "La fecha y hora de la cita debe ser futura")
        LocalDateTime fechaHora,
        @NotBlank(message = "El motivo es obligatorio")
        String motivo,
        @NotNull(message = "Debe indicar la mascota")
        Long mascotaId,
        @NotNull(message = "Debe indicar el veterinario")
        Long veterinarioId
) {
}
