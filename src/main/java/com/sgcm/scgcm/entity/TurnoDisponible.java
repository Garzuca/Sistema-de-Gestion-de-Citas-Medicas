package com.sgcm.scgcm.entity;

import com.sgcm.scgcm.role.EstadoTurno;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Entity
@Setter
@Getter
@Table(name = "turno_disponible")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TurnoDisponible {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;


    @NotNull(message = "la especialidad es obligatoria")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "especialidad_id", nullable = false)
    private Especialidad especialidad;

    @NotNull(message = "la fecha es obligatoria")
    @Column(name = "fecha")
    private LocalDate fecha;

    @NotNull(message = "el total de fichas es obligatorio")
    @Min(value = 1, message = "el total de fichas debe ser mayor a 0")
    @Column(name = "total_fichas")
    private Integer totalFichas;

    @NotNull(message = "las fichas son obligatorias")
    @Min(value = 0, message = "las fichas disponiles no pueden ser negativas")
    @Column(name = "fichas_disponibles")
    private Integer fichasDisponibles;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;
    @PrePersist
    public void prePersist() {
        if (fichasDisponibles == null) {
            fichasDisponibles = totalFichas;
        }
    }
}
