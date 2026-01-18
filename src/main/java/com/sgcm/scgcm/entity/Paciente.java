package com.sgcm.scgcm.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Getter
@Setter
@Builder
@Table(name = "paciente")
public class Paciente {

    public Paciente() {
    }

    public Paciente(Integer id, String ci, String nombre, String telefono) {
        this.id = id;
        this.ci = ci;
        this.nombre = nombre;
        this.telefono = telefono;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "el CIes obligatorio")
    @Size(min = 7, max = 8,message = "el ci debe tener meximo 8 caracteres y minimo 7")
    @Column(name = "ci", nullable = false, unique = true, length = 15)
    private String ci;

    @NotBlank(message = "el nombre es obligatorio")
    @Size(min = 5, max = 100, message ="el nombredebe tener minimo 5 y maximo 100 caracteres")
    @Column(name = "nombre", nullable = false)
    private String nombre;

    @NotBlank(message = "el telefono es obligatorio")
    @Column(name = "telefono", nullable = false, length = 20)
    private String telefono;
}
