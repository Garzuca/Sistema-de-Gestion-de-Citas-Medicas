package com.sgcm.scgcm.dto.Especialidad;

import com.sgcm.scgcm.entity.Especialidad;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EspecialidadDTO(
        Integer id,
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre no puede exceder 50 caracteres")
        String nombre,
        Boolean activa
) {

    public static EspecialidadDTO fromEntity(Especialidad especialidad){
        return new EspecialidadDTO(
                especialidad.getId(),
                especialidad.getNombre(),
                especialidad.getActiva());
    }

    public Especialidad toEntity(){
        Especialidad especialidad = new Especialidad();
        especialidad.setId(this.id);
        especialidad.setNombre(this.nombre);
        especialidad.setActiva(this.activa);

        return especialidad;
    }
}
