package com.TallerVetTurno.VetTurno.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PropietarioRequest(@NotBlank String nombre, @Email String email, @NotBlank String telefono) {
}
