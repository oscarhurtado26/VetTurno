package com.TallerVetTurno.VetTurno.repository;

import com.TallerVetTurno.VetTurno.model.Cita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    boolean existsByVeterinarioIdAndFechaHora(Long veterinarioId, LocalDateTime fechaHora);

    List<Cita> findByVeterinarioId(Long veterinarioId);

    List<Cita> findByVeterinarioIdOrderByFechaHoraAsc(Long veterinarioId);
}
