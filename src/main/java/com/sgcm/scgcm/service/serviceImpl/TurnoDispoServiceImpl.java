package com.sgcm.scgcm.service.serviceImpl;

import com.sgcm.scgcm.dto.turnosDisponibleDTO.TurnoDisponibleDTO;
import com.sgcm.scgcm.dto.turnosDisponibleDTO.TurnoDisponibleSimpleDTO;
import com.sgcm.scgcm.entity.Especialidad;
import com.sgcm.scgcm.entity.TurnoDisponible;
import com.sgcm.scgcm.repository.EspecialidadRepository;
import com.sgcm.scgcm.repository.TurnoDisponibleRepository;
import com.sgcm.scgcm.service.TurnoDisponibleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class TurnoDispoServiceImpl implements TurnoDisponibleService {

    private final TurnoDisponibleRepository turnoDisponibleRepository;
    private final EspecialidadRepository especialidadRepository;

    private Especialidad getEspecialidadById(Integer especialidadId) {
        return especialidadRepository.findById(especialidadId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe una especialidad con el ID proporcionado"));
    }

    private TurnoDisponible getTurnoById(Integer id) {
        return turnoDisponibleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Turno no encontrado"));
    }

    @Transactional(readOnly = true)
    @Override
    public List<TurnoDisponibleDTO> findAll() {
        log.info("Listando todos los turnos disponibles");
        return turnoDisponibleRepository.findAll()
                .stream()
                .map(TurnoDisponibleDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public List<TurnoDisponibleDTO> findByEspecialidadId(Integer especialidadId) {
        log.info("Listando turnos por especialidad");
        Especialidad especialidad = getEspecialidadById(especialidadId);
        return turnoDisponibleRepository.findByEspecialidad(especialidad).stream()
                .map(TurnoDisponibleDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public TurnoDisponibleDTO findById(Integer id) {
        log.info("Buscando turno por id");
        return TurnoDisponibleDTO.fromEntity(getTurnoById(id));
    }

    @Transactional(readOnly = true)
    @Override
    public List<TurnoDisponibleDTO> findByFechaRange(LocalDate startDate, LocalDate endDate) {
        log.info("Buscando turnos entre las fechas {}, {}", startDate, endDate);
        if (startDate.isAfter(endDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha de inicio no puede ser posterior a la de fin");
        }
        return turnoDisponibleRepository.findByFechaBetween(startDate, endDate).stream()
                .map(TurnoDisponibleDTO::fromEntity)
                .toList();
    }

    @Override
    public TurnoDisponibleDTO create(TurnoDisponibleDTO dto) {
        log.info("Creando turnos");
        Especialidad especialidad = getEspecialidadById(dto.especialidadId());

        if (dto.fecha().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se puede crear turnos en fechas pasadas");
        }

        if (turnoDisponibleRepository.existsByEspecialidadAndFecha(especialidad, dto.fecha())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ya existe un turno para esa especialidad y fecha");
        }

        if (dto.fichasDisponibles() > dto.totalFichas()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Las fichas disponibles no pueden superar al total de fichas");
        }

        TurnoDisponible turno = new TurnoDisponible();
        turno.setEspecialidad(especialidad);
        turno.setFecha(dto.fecha());
        turno.setTotalFichas(dto.totalFichas());
        turno.setFichasDisponibles(dto.fichasDisponibles());
        turno.setActivo(true);

        TurnoDisponible saved = turnoDisponibleRepository.save(turno);
        return TurnoDisponibleDTO.fromEntity(saved);
    }

    public TurnoDisponibleDTO update(Integer id, TurnoDisponibleDTO dto) {
        log.info("Actualizando turno con ID: {}", id);
        TurnoDisponible turno = getTurnoById(id);
        Especialidad especialidad = getEspecialidadById(dto.especialidadId());

        if (dto.fecha().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pueden modificar turnos en fechas pasadas");
        }
        if (!dto.especialidadId().equals(turno.getEspecialidad().getId()) || !dto.fecha().equals(turno.getFecha())) {
            if (turnoDisponibleRepository.existsByEspecialidadAndFecha(especialidad, dto.fecha())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ya existe un turno para esta especialidad y fecha");
            }
        }
        if (dto.fichasDisponibles() > dto.totalFichas()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Las fichas disponibles no pueden superar el total de fichas");
        }

        turno.setEspecialidad(especialidad);
        turno.setFecha(dto.fecha());
        turno.setTotalFichas(dto.totalFichas());
        turno.setFichasDisponibles(dto.fichasDisponibles());
        turno.setActivo(dto.activo());
        TurnoDisponible updated = turnoDisponibleRepository.save(turno);
        return TurnoDisponibleDTO.fromEntity(updated);
    }

    public void cancel(Integer id) {
        log.info("Cancelando turno con ID: {}", id);
        TurnoDisponible turno = getTurnoById(id);
        turno.setActivo(false);
        turnoDisponibleRepository.save(turno);
    }

    // Métodos para las citas

    @Override
    public List<TurnoDisponibleSimpleDTO> findDisponibles(Integer especialidadId, LocalDate fecha) {
        log.info("Buscando turnos disponibles para especialidad de id: {}", especialidadId);
        Especialidad especialidad = getEspecialidadById(especialidadId);
        return turnoDisponibleRepository.findAndLockByEspecialidadAndFecha(especialidad, fecha)
                .stream()
                .filter(t -> t.isActivo() && t.getFichasDisponibles() > 0)
                .map(TurnoDisponibleSimpleDTO::fromEntity)
                .toList();
    }

    @Override
    public List<TurnoDisponibleSimpleDTO> findDisponiblesByEspecialidad(Integer especialidadId) {
        log.info("Buscando todas las fechas disponibles para una especialidad");
        Especialidad especialidad = getEspecialidadById(especialidadId);
        return turnoDisponibleRepository.findByEspecialidad(especialidad)
                .stream()
                .filter(t -> t.isActivo() && t.getFichasDisponibles() > 0 && !t.getFecha().isBefore(LocalDate.now()))
                .map(TurnoDisponibleSimpleDTO::fromEntity)
                .toList();
    }
}
