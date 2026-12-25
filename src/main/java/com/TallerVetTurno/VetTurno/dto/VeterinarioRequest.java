package com.TallerVetTurno.VetTurno.dto;

import jakarta.validation.constraints.NotBlank;

public record VeterinarioRequest(@NotBlank String nombre, @NotBlank String especialidad) {
}
