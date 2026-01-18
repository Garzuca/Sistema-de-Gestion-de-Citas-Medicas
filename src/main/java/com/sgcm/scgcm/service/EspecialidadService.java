package com.sgcm.scgcm.service;

import com.sgcm.scgcm.dto.Especialidad.EspecialidadDTO;
import jakarta.validation.Valid;

import java.util.List;

public interface EspecialidadService {
    List<EspecialidadDTO> findAll();
    EspecialidadDTO findById(Integer id);
    EspecialidadDTO create(@Valid EspecialidadDTO dto);
    EspecialidadDTO update(Integer id, @Valid EspecialidadDTO dto);
    void disable(Integer id);
}
