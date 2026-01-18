package com.sgcm.scgcm.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CitaRequestDTO(
        @NotBlank(message = "El CI es obligatorio")
        @Size(max = 15, message = "El CI no puede exceder 15 caracteres")
        String ci,
        @NotBlank(message = "El teléfono es obligatorio")
        @Size(max = 20, message = "El teléfono no puede exceder 20 caracteres")
        String telefono,
        @NotNull(message = "La especialidad es obligatoria")
        Integer especialidadId,
        @NotNull(message = "La fecha es obligatoria")
        @FutureOrPresent(message = "La fecha no puede ser pasada")
        LocalDate fecha
) {}
