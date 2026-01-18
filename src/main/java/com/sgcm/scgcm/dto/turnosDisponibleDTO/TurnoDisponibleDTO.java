package com.sgcm.scgcm.dto.turnosDisponibleDTO;

import com.sgcm.scgcm.entity.TurnoDisponible;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record TurnoDisponibleDTO(
        Integer id,
        @NotNull(message = "la especialidad es obligatoria")
        Integer especialidadId,
        @NotNull(message = "la fecha es obligatoria")
        @FutureOrPresent(message = "la fecha no puede ser pasada")
        LocalDate fecha,
        @NotNull(message = "el total de fichas es obligatorio")
        @Min(value = 1,message = "el total de fichas debe ser mayor a 0")
        Integer totalFichas,
        @NotNull(message = "las fichas disponibles son obligatorias")
        @Min(value = 0, message = "las fichas disponibles no pueden ser negativas")
        Integer fichasDisponibles,
        boolean activo
) {

    public static TurnoDisponibleDTO fromEntity(TurnoDisponible turno){
        return new TurnoDisponibleDTO(
                turno.getId(),
                turno.getEspecialidad().getId(),
                turno.getFecha(),
                turno.getTotalFichas(),
                turno.getFichasDisponibles(),
                turno.isActivo()
        );
    }

    // Se elimina el método toEntity. La construcción de la entidad
    // ahora es responsabilidad de la capa de servicio para manejar
    // correctamente la asociación con Especialidad.

}
