package com.sgcm.scgcm.dto;

public record AuthResponseDTO(
        String token,
        String username,
        String rol,
        Long id,
        String mensaje
) {
}
