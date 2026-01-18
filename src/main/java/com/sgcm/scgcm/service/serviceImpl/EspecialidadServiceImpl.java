package com.sgcm.scgcm.service.serviceImpl;


import com.sgcm.scgcm.dto.Especialidad.EspecialidadDTO;
import com.sgcm.scgcm.entity.Especialidad;
import com.sgcm.scgcm.repository.EspecialidadRepository;
import com.sgcm.scgcm.service.EspecialidadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EspecialidadServiceImpl implements EspecialidadService {
    private final EspecialidadRepository especialidadRepository;

    private Especialidad getEspecialidadById(Integer id) {
        return especialidadRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Especialidad no encontrada"));
    }

    @Transactional(readOnly = true)
    @Override
    public List<EspecialidadDTO> findAll() {
        log.info("Listando todas las especialidades");
        return especialidadRepository.findAll().stream()
                .map(EspecialidadDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public EspecialidadDTO findById(Integer id) {
        log.info("Buscando especialidad por su id: {}", id);
        Especialidad especialidad = getEspecialidadById(id);
        return EspecialidadDTO.fromEntity(especialidad);
    }

    @Override
    public EspecialidadDTO create(EspecialidadDTO dto) {
        log.info("Creando nueva especialidad: {}", dto.nombre());
        if (especialidadRepository.existsByNombre(dto.nombre())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre de la especialidad ya existe");
        }
        Especialidad especialidad = dto.toEntity();
        especialidad.setActiva(true);
        Especialidad saved = especialidadRepository.save(especialidad);
        return EspecialidadDTO.fromEntity(saved);
    }

    @Override
    public EspecialidadDTO update(Integer id, EspecialidadDTO dto) {
        log.info("Actualizando información de la especialidad: {}", dto.nombre());
        Especialidad especialidad = getEspecialidadById(id);

        if (dto.nombre() != null && !dto.nombre().equals(especialidad.getNombre()) && especialidadRepository.existsByNombreAndIdNot(dto.nombre(), id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre de la especialidad ya existe");
        }

        especialidad.setNombre(dto.nombre() != null ? dto.nombre() : especialidad.getNombre());
        especialidad.setActiva(dto.activa());
        Especialidad updated = especialidadRepository.save(especialidad);
        return EspecialidadDTO.fromEntity(updated);
    }

    @Override
    public void disable(Integer id) {
        log.info("Deshabilitando especialidad con id: {}", id);
        Especialidad especialidad = getEspecialidadById(id);
        especialidad.setActiva(false);
        especialidadRepository.save(especialidad);
    }
}
