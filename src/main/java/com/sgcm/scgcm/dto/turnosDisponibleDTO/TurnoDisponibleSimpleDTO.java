package com.sgcm.scgcm.dto.turnosDisponibleDTO;

import com.sgcm.scgcm.entity.TurnoDisponible;

import java.time.LocalDate;

public record TurnoDisponibleSimpleDTO(
        Integer especialidadId,
        LocalDate fecha,
        Integer fichasDisponibles
) {
    public static TurnoDisponibleSimpleDTO fromEntity(TurnoDisponible dto){
        return new TurnoDisponibleSimpleDTO(
                dto.getEspecialidad().getId(),
                dto.getFecha(),
                dto.getFichasDisponibles()
        );
    }
}
