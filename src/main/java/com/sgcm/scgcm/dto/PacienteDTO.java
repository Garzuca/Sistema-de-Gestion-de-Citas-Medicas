package com.sgcm.scgcm.dto;

import com.sgcm.scgcm.entity.Paciente;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PacienteDTO {
    public record PacienteResponseDTO(
            Integer id,
            String ci,
            String nombre,
            String telefono
    ){
        public static PacienteResponseDTO fromEntity(Paciente paciente){
            return new PacienteResponseDTO(
                    paciente.getId(),
                    paciente.getCi(),
                    paciente.getNombre(),
                    paciente.getTelefono()
            );
        }
    }

    public record CreateUpdatePacienteDTO(
            @NotBlank(message = "el ci no puede estar en blanco") @Size(min = 5, max = 8, message = "el ci debe tener entre 5 y 8 caracteres") String ci,
            @NotBlank(message = "el nombre no puede estar vacio") String nombre,
            @NotBlank(message = "el nombre no puede estar vacio") String telefono) {
        public Paciente toEntity(){
            Paciente paciente = new Paciente();
            paciente.setCi(this.ci);
            paciente.setNombre(this.nombre);
            paciente.setTelefono(this.telefono);

            return paciente;
        }
    }
}
