package com.TallerVetTurno.VetTurno.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.antlr.v4.runtime.misc.NotNull;

import java.time.LocalDate;

@Entity
@Table(name = "Citas")
public class Cita {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private LocalDate fechaCita;
    @NotBlank
    private String motivo;

    public Cita(){

    }

    public Cita(long id, LocalDate fechaCita, String motivo) {
        this.id = id;
        this.fechaCita = fechaCita;
        this.motivo = motivo;
    }

    @NotNull
    @ManyToOne
    @JoinColumn(name = "mascota_id")
    private Mascota mascota;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "veterinario_id")
    private Veterinario veterinario;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public LocalDate getFechaCita() {
        return fechaCita;
    }

    public void setFechaCita(LocalDate fechaCita) {
        this.fechaCita = fechaCita;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}
