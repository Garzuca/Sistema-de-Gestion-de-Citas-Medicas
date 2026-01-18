package com.sgcm.scgcm.service;

import com.sgcm.scgcm.dto.CitaRequestDTO;
import com.sgcm.scgcm.dto.CitaResponseDTO;
import jakarta.validation.Valid;

public interface CitaService {
    CitaResponseDTO create(@Valid CitaRequestDTO dto);
    CitaResponseDTO findByIdAndPaciente(Integer id,String ci, String telefono);
    void cancel(Integer id, String ci, String telefono);

}
