package com.sgcm.scgcm.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(
        @NotBlank(message = "el username es obligatorio")
        String username,
        @NotBlank(message = "la contraseña es obligatorio")
        String password
) {
}
