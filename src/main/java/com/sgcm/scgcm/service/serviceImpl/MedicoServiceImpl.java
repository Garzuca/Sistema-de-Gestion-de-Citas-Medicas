package com.sgcm.scgcm.service.serviceImpl;

import com.sgcm.scgcm.dto.medicoDTO.MedicoDTO;
import com.sgcm.scgcm.entity.Medico;
import com.sgcm.scgcm.repository.EspecialidadRepository;
import com.sgcm.scgcm.repository.MedicoRepository;
import com.sgcm.scgcm.service.MedicoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class MedicoServiceImpl implements MedicoService {

    private final MedicoRepository medicoRepository;
    private final EspecialidadRepository especialidadRepository;

    private Medico getMedicoById(Integer id) {
        return medicoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Médico no encontrado"));
    }

    private void checkEspecialidadExists(Integer especialidadId) {
        if (!especialidadRepository.existsById(especialidadId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Especialidad no existente");
        }
    }

    @Transactional(readOnly = true)
    @Override
    public List<MedicoDTO> findAll() {
        log.info("Buscando todos los médicos");
        return medicoRepository.findAll().stream()
                .map(MedicoDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public List<MedicoDTO> findByEspecialidadId(Integer especialidadId) {
        log.info("Buscando médico según su especialidad: {}", especialidadId);
        checkEspecialidadExists(especialidadId);
        return medicoRepository.findByEspecialidadId(especialidadId).stream()
                .map(MedicoDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public MedicoDTO findById(Integer id) {
        log.info("Buscando médico por su id: {}", id);
        return MedicoDTO.fromEntity(getMedicoById(id));
    }

    @Override
    public MedicoDTO create(MedicoDTO dto) {
        log.info("Creando un nuevo médico");
        checkEspecialidadExists(dto.especialidadId());
        if (medicoRepository.existsByNombreAndIdNot(dto.nombre(), null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre del médico ya existe");
        }
        Medico medico = dto.toEntity();
        medico.setActivo(true);
        Medico saved = medicoRepository.save(medico);
        return MedicoDTO.fromEntity(saved);
    }

    @Override
    public MedicoDTO update(Integer id, MedicoDTO dto) {
        log.info("Actualizando info del médico: {} con id {}", dto.nombre(), id);
        Medico medico = getMedicoById(id);
        checkEspecialidadExists(dto.especialidadId());

        if (dto.nombre() != null && !dto.nombre().equals(medico.getNombre()) && medicoRepository.existsByNombreAndIdNot(dto.nombre(), id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre del médico ya existe");
        }
        medico.setNombre(dto.nombre() != null ? dto.nombre() : medico.getNombre());
        medico.setEspecialidadId(dto.especialidadId());
        medico.setActivo(dto.activo());
        Medico updated = medicoRepository.save(medico);
        return MedicoDTO.fromEntity(updated);
    }

    @Override
    public MedicoDTO updateEspecialidad(Integer id, Integer especialidadId) {
        log.info("Actualizando la especialidad del médico con id: {}", id);
        Medico medico = getMedicoById(id);
        checkEspecialidadExists(especialidadId);
        medico.setEspecialidadId(especialidadId);
        Medico updated = medicoRepository.save(medico);
        return MedicoDTO.fromEntity(updated);
    }

    @Override
    public void disable(Integer id) {
        log.info("Se está deshabilitando al médico de id: {}", id);
        Medico medico = getMedicoById(id);
        medico.setActivo(false);
        medicoRepository.save(medico);
    }
}
