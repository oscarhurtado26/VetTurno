package com.TallerVetTurno.VetTurno.controller;

import com.TallerVetTurno.VetTurno.dto.PropietarioDTO;
import com.TallerVetTurno.VetTurno.dto.PropietarioRequest;
import com.TallerVetTurno.VetTurno.service.PropietarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/propietario")
public class PropietarioController {

    private final PropietarioService propietarioService;

    public PropietarioController(PropietarioService propietarioService) {
        this.propietarioService = propietarioService;
    }

    @GetMapping
    public List<PropietarioDTO> listarPropietarios() {
        return propietarioService.listarPropietarios();
    }

    @GetMapping("/{id}")
    public PropietarioDTO obtenerPorId(@PathVariable Long id) {
        return propietarioService.obtenerPorId(id);
    }

    @PostMapping("/crear")
    @ResponseStatus(HttpStatus.CREATED)
    public PropietarioDTO crearPropietario(@Valid @RequestBody PropietarioRequest request) {
        return propietarioService.agregarPropietario(request);
    }
}
