package com.sgcm.scgcm.service;

import com.sgcm.scgcm.dto.medicoDTO.MedicoDTO;
import com.sgcm.scgcm.entity.Medico;
import jakarta.validation.Valid;

import java.util.List;

public interface MedicoService {
    List<MedicoDTO> findAll();
    List<MedicoDTO> findByEspecialidadId(Integer especialidadId);
    MedicoDTO findById(Integer especialidadId);
    MedicoDTO create(@Valid MedicoDTO dto);
    MedicoDTO update(Integer id, MedicoDTO dto);
    MedicoDTO updateEspecialidad(Integer id, Integer especialidadId);
    void disable(Integer id);
}
