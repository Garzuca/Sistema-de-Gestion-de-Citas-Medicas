package com.sgcm.scgcm.service;

import com.sgcm.scgcm.dto.PacienteDTO;
import com.sgcm.scgcm.entity.Paciente;

import java.util.List;

public interface PacienteService {
    List<PacienteDTO.PacienteResponseDTO> listarPacientes();
    PacienteDTO.PacienteResponseDTO crearPaciente(PacienteDTO.CreateUpdatePacienteDTO paciente);
    PacienteDTO.PacienteResponseDTO actualizarPaciente(Integer id,PacienteDTO.CreateUpdatePacienteDTO dto);
    PacienteDTO.PacienteResponseDTO obtenerPacientePorCi(String ci);
    PacienteDTO.PacienteResponseDTO obtenerPacientePorId(Integer id);
    void eliminarPacientePorId(Integer id);

}
