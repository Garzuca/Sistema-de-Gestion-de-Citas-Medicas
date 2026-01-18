package com.sgcm.scgcm.dto;

import com.sgcm.scgcm.entity.Cita;

import java.time.LocalDate;

public record CitaResponseDTO(
        Integer id, // Ticket
        Integer especialidadId,
        LocalDate fecha,
        String estado
) {
    public static CitaResponseDTO fromEntity(Cita cita) {
        // Si la fecha de la cita ya pasó y el estado aún es PROGRAMADO, se considera VENCIDA.
        String estado = (cita.getFecha().isBefore(LocalDate.now()) && "PROGRAMADO".equals(cita.getEstado().name()))
                ? "VENCIDA" : cita.getEstado().name();

        return new CitaResponseDTO(
                cita.getId(),
                cita.getEspecialidad().getId(),
                cita.getFecha(),
                estado
        );
    }
}
