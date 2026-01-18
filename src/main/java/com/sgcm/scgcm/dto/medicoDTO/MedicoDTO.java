package com.sgcm.scgcm.dto.medicoDTO;

import com.sgcm.scgcm.entity.Medico;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MedicoDTO(
        Integer id,
        @NotBlank(message = "el nombre es obligatorio")
        @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
        String nombre,
        @NotNull(message = "la especialidad es obligatoria")
        Integer especialidadId,
        boolean activo
) {
    public static MedicoDTO fromEntity(Medico medico){
        return new MedicoDTO(
                medico.getId(),
                medico.getNombre(),
                medico.getEspecialidadId(),
                medico.getActivo()
        );
    }

    public Medico toEntity(){
        Medico medico = new Medico();
        medico.setId(this.id);
        medico.setNombre(this.nombre);
        medico.setEspecialidadId(this.especialidadId);
        medico.setActivo(this.activo);

        return medico;
    }
}
