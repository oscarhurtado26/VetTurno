package com.TallerVetTurno.VetTurno.controller;

import com.TallerVetTurno.VetTurno.dto.MascotaDTO;
import com.TallerVetTurno.VetTurno.dto.MascotaRequest;
import com.TallerVetTurno.VetTurno.service.MascotaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mascota")
public class MascotaController {

    private final MascotaService mascotaService;

    public MascotaController(MascotaService mascotaService) {
        this.mascotaService = mascotaService;
    }

    @GetMapping
    public List<MascotaDTO> listarMascotas() {
        return mascotaService.listarMascotas();
    }

    @GetMapping("/{id}")
    public MascotaDTO obtenerPorId(@PathVariable Long id) {
        return mascotaService.obtenerPorId(id);
    }

    @GetMapping("/propietario/{propietarioId}")
    public List<MascotaDTO> listarPorPropietario(@PathVariable Long propietarioId) {
        return mascotaService.listarPorPropietario(propietarioId);
    }

    @PostMapping("/crear")
    @ResponseStatus(HttpStatus.CREATED)
    public MascotaDTO crearMascota(@Valid @RequestBody MascotaRequest request) {
        return mascotaService.agregarMascota(request);
    }

    @PutMapping("/{id}")
    public MascotaDTO actualizarMascota(@PathVariable Long id, @Valid @RequestBody MascotaRequest request) {
        return mascotaService.actualizarMascota(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarMascota(@PathVariable Long id) {
        mascotaService.eliminarMascota(id);
    }
}
