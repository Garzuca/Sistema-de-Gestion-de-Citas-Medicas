package com.sgcm.scgcm.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.sgcm.scgcm.role.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequestDTO(
        @NotBlank(message = "el username es obligatorio")
        @Size(min = 3,max = 20, message = "el username debe tener entre 3 y 20 caracteres")
        String username,
        @NotBlank(message = "la contraseña es obligatoria")
        @Size(min = 8, message = "la contraseña debe tener al menos 8 caracteres")
        String password,
        @NotNull(message = "el rol es obligatorio")
        Rol rol
) {
        //constructor personalizado apra validar el rol desde string
}
