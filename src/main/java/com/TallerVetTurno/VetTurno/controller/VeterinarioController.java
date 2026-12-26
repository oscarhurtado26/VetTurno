package com.TallerVetTurno.VetTurno.controller;

import com.TallerVetTurno.VetTurno.dto.VeterinarioDTO;
import com.TallerVetTurno.VetTurno.dto.VeterinarioRequest;
import com.TallerVetTurno.VetTurno.service.VeterinarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/veterinario")
public class VeterinarioController {

    private final VeterinarioService veterinarioService;

    public VeterinarioController(VeterinarioService veterinarioService) {
        this.veterinarioService = veterinarioService;
    }

    @GetMapping
    public List<VeterinarioDTO> listarVeterinarios() {
        return veterinarioService.listarVeterinarios();
    }

    @GetMapping("/{id}")
    public VeterinarioDTO obtenerVeterinarioPorId(@PathVariable Long id) {
        return veterinarioService.obtenerPorId(id);
    }

    @PostMapping("/crear")
    @ResponseStatus(HttpStatus.CREATED)
    public VeterinarioDTO crearVeterinario(@Valid @RequestBody VeterinarioRequest request) {
        return veterinarioService.agregarVeterinario(request);
    }
}
