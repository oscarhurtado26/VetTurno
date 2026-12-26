package com.TallerVetTurno.VetTurno.service;

import com.TallerVetTurno.VetTurno.dto.CitaDTO;
import com.TallerVetTurno.VetTurno.dto.CitaRequest;
import com.TallerVetTurno.VetTurno.model.Cita;
import com.TallerVetTurno.VetTurno.model.Mascota;
import com.TallerVetTurno.VetTurno.model.Veterinario;
import com.TallerVetTurno.VetTurno.repository.CitaRepository;
import com.TallerVetTurno.VetTurno.repository.MascotaRepository;
import com.TallerVetTurno.VetTurno.repository.VeterinarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CitaService {
    private final CitaRepository citaRepository;
    private final MascotaRepository mascotaRepository;
    private final VeterinarioRepository veterinarioRepository;

    public CitaService(
            CitaRepository citaRepository,
            MascotaRepository mascotaRepository,
            VeterinarioRepository veterinarioRepository
    ) {
        this.citaRepository = citaRepository;
        this.mascotaRepository = mascotaRepository;
        this.veterinarioRepository = veterinarioRepository;
    }

    public CitaDTO agendar(CitaRequest request) {
        if (!request.fechaHora().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La fecha y hora de la cita debe ser futura."
            );
        }

        Mascota mascota = mascotaRepository.findById(request.mascotaId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Mascota no encontrada."
                ));

        Veterinario veterinario = veterinarioRepository.findById(request.veterinarioId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Veterinario no encontrado."
                ));

        if (citaRepository.existsByVeterinarioIdAndFechaHora(veterinario.getId(), request.fechaHora())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El veterinario ya tiene una cita en ese horario."
            );
        }

        Cita cita = new Cita(request.fechaHora(), request.motivo(), mascota, veterinario);
        Cita guardada = citaRepository.save(cita);
        return convertirADTO(guardada);
    }

    public List<CitaDTO> listarTodas() {
        return citaRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    public List<CitaDTO> listarPorVeterinario(Long veterinarioId) {
        if (!veterinarioRepository.existsById(veterinarioId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Veterinario no encontrado."
            );
        }

        return citaRepository.findByVeterinarioIdOrderByFechaHoraAsc(veterinarioId).stream()
                .map(this::convertirADTO)
                .toList();
    }

    private CitaDTO convertirADTO(Cita cita) {
        return new CitaDTO(
                cita.getId(),
                cita.getFechaHora(),
                cita.getMotivo(),
                cita.getMascota().getNombre(),
                cita.getMascota().getPropietario().getNombre(),
                cita.getVeterinario().getNombre()
        );
    }

}
