package com.TallerVetTurno.VetTurno.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MascotaRequest(@NotBlank String nombre, @NotBlank String especie, String raza, @NotNull Long propietarioId) {
}
