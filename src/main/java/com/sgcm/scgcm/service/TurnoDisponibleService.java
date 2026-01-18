package com.sgcm.scgcm.service;

import com.sgcm.scgcm.dto.turnosDisponibleDTO.TurnoDisponibleDTO;
import com.sgcm.scgcm.dto.turnosDisponibleDTO.TurnoDisponibleSimpleDTO;
import jakarta.validation.Valid;

import java.time.LocalDate;
import java.util.List;

public interface TurnoDisponibleService {
    List<TurnoDisponibleDTO> findAll();
    List<TurnoDisponibleDTO> findByEspecialidadId(Integer especialidadId);
    TurnoDisponibleDTO findById(Integer id);
    List<TurnoDisponibleDTO> findByFechaRange(LocalDate startDate, LocalDate endDate);
    TurnoDisponibleDTO create(@Valid TurnoDisponibleDTO dto);
    TurnoDisponibleDTO update(Integer id, TurnoDisponibleDTO dto);
    void cancel(Integer id);

    //metodods de cita
    List<TurnoDisponibleSimpleDTO> findDisponibles(Integer especialidadId,LocalDate fecha);
    List<TurnoDisponibleSimpleDTO> findDisponiblesByEspecialidad(Integer especialidadId);
}
