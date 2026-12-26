package com.TallerVetTurno.VetTurno.controller;


import com.TallerVetTurno.VetTurno.dto.CitaDTO;
import com.TallerVetTurno.VetTurno.dto.CitaRequest;
import com.TallerVetTurno.VetTurno.service.CitaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/citas")
public class CitaController {
    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    @PostMapping("/crear")
    @ResponseStatus(HttpStatus.CREATED)
    public CitaDTO agendar(@Valid @RequestBody CitaRequest request) {
        return citaService.agendar(request);
    }

    @GetMapping
    public List<CitaDTO> listar(@RequestParam(required = false) Long veterinarioId) {
        if (veterinarioId != null) {
            return citaService.listarPorVeterinario(veterinarioId);
        }
        return citaService.listarTodas();
    }

    @GetMapping("/veterinario/{veterinarioId}")
    public List<CitaDTO> listarAgendaPorVeterinario(@PathVariable Long veterinarioId) {
        return citaService.listarPorVeterinario(veterinarioId);
    }
}
