package com.TallerVetTurno.VetTurno.service;

import com.TallerVetTurno.VetTurno.dto.PropietarioDTO;
import com.TallerVetTurno.VetTurno.dto.PropietarioRequest;
import com.TallerVetTurno.VetTurno.model.Propietario;
import com.TallerVetTurno.VetTurno.repository.PropietarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PropietarioService {

    private final PropietarioRepository propietarioRepository;

    public PropietarioService(PropietarioRepository propietarioRepository) {
        this.propietarioRepository = propietarioRepository;
    }

    public PropietarioDTO agregarPropietario(PropietarioRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El propietario no puede ser nulo");
        }
        Propietario propietario = new Propietario();
        propietario.setNombre(request.nombre());
        propietario.setEmail(request.email());
        propietario.setTelefono(request.telefono());

        return aDTO(propietarioRepository.save(propietario));
    }

    public List<PropietarioDTO> listarPropietarios() {
        return propietarioRepository.findAll()
                .stream()
                .map(this::aDTO)
                .toList();
    }

    public PropietarioDTO obtenerPorId(Long id) {
        Propietario propietario = propietarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Propietario no encontrado: " + id));
        return aDTO(propietario);
    }

    private PropietarioDTO aDTO(Propietario propietario) {
        return new PropietarioDTO(
                propietario.getId(),
                propietario.getNombre(),
                propietario.getEmail(),
                propietario.getTelefono()
        );
    }
}

