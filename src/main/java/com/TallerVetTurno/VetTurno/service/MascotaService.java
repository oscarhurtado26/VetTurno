package com.TallerVetTurno.VetTurno.service;

import com.TallerVetTurno.VetTurno.dto.MascotaDTO;
import com.TallerVetTurno.VetTurno.dto.MascotaRequest;
import com.TallerVetTurno.VetTurno.model.Mascota;
import com.TallerVetTurno.VetTurno.model.Propietario;
import com.TallerVetTurno.VetTurno.repository.MascotaRepository;
import com.TallerVetTurno.VetTurno.repository.PropietarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MascotaService {

    private final PropietarioRepository propietarioRepository;
    private final MascotaRepository mascotaRepository;

    public MascotaService(PropietarioRepository propietarioRepository, MascotaRepository mascotaRepository) {
        this.propietarioRepository = propietarioRepository;
        this.mascotaRepository = mascotaRepository;
    }

    public List<MascotaDTO> listarMascotas() {
        return mascotaRepository.findAll()
                .stream()
                .map(this::aDTO)
                .toList();
    }

    public List<MascotaDTO> listarPorPropietario(Long propietarioId) {
        if (!propietarioRepository.existsById(propietarioId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Propietario no encontrado: " + propietarioId);
        }
        return mascotaRepository.findByPropietarioId(propietarioId)
                .stream()
                .map(this::aDTO)
                .toList();
    }

    public MascotaDTO obtenerPorId(Long id) {
        return aDTO(buscarEntidadPorId(id));
    }

    public MascotaDTO agregarMascota(MascotaRequest request) {
        Propietario propietario = resolverPropietario(request.propietarioId());

        Mascota mascota = new Mascota();
        mascota.setNombre(request.nombre());
        mascota.setEspecie(request.especie());
        mascota.setRaza(request.raza());
        mascota.setPropietario(propietario);

        return aDTO(mascotaRepository.save(mascota));
    }

    public MascotaDTO actualizarMascota(Long id, MascotaRequest request) {
        Mascota existente = buscarEntidadPorId(id);
        Propietario propietario = resolverPropietario(request.propietarioId());

        existente.setNombre(request.nombre());
        existente.setEspecie(request.especie());
        existente.setRaza(request.raza());
        existente.setPropietario(propietario);

        return aDTO(mascotaRepository.save(existente));
    }

    public void eliminarMascota(Long id) {
        Mascota existente = buscarEntidadPorId(id);
        mascotaRepository.delete(existente);
    }

    private Mascota buscarEntidadPorId(Long id) {
        return mascotaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mascota no encontrada: " + id));
    }

    private Propietario resolverPropietario(Long propietarioId) {
        if (propietarioId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe indicar el id del propietario");
        }
        return propietarioRepository.findById(propietarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Propietario no encontrado: " + propietarioId));
    }

    private MascotaDTO aDTO(Mascota mascota) {
        return new MascotaDTO(
                mascota.getId(),
                mascota.getNombre(),
                mascota.getEspecie(),
                mascota.getRaza(),
                mascota.getPropietario().getId(),
                mascota.getPropietario().getNombre()
        );
    }
}
