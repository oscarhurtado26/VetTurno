package com.TallerVetTurno.VetTurno.dto;

import java.time.LocalDateTime;

public record CitaDTO(
        Long id,
        LocalDateTime fechaHora,
        String motivo,
        String mascotaNombre,
        String responsableNombre,
        String veterinarioNombre
) {
}
