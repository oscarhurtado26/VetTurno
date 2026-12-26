package com.TallerVetTurno.VetTurno.service;

import com.TallerVetTurno.VetTurno.dto.VeterinarioDTO;
import com.TallerVetTurno.VetTurno.dto.VeterinarioRequest;
import com.TallerVetTurno.VetTurno.model.Veterinario;
import com.TallerVetTurno.VetTurno.repository.VeterinarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class VeterinarioService {

    private final VeterinarioRepository veterinarioRepository;

    public VeterinarioService(VeterinarioRepository veterinarioRepository) {
        this.veterinarioRepository = veterinarioRepository;
    }

    public VeterinarioDTO agregarVeterinario(VeterinarioRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El veterinario no puede ser nulo");
        }
        Veterinario veterinario = new Veterinario();
        veterinario.setNombre(request.nombre());
        veterinario.setEspecialidad(request.especialidad());

        Veterinario guardado = veterinarioRepository.save(veterinario);
        return aDTO(guardado);
    }

    public List<VeterinarioDTO> listarVeterinarios() {
        return veterinarioRepository.findAll()
                .stream()
                .map(this::aDTO)
                .toList();
    }

    public VeterinarioDTO obtenerPorId(Long id) {
        Veterinario veterinario = veterinarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Veterinario no encontrado."));
        return aDTO(veterinario);
    }

    private VeterinarioDTO aDTO(Veterinario veterinario) {
        return new VeterinarioDTO(
                veterinario.getId(),
                veterinario.getNombre(),
                veterinario.getEspecialidad()
        );
    }
}
