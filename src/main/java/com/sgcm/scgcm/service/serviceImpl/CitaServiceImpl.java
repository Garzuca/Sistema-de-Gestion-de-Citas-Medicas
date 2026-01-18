package com.sgcm.scgcm.service.serviceImpl;

import com.sgcm.scgcm.dto.CitaRequestDTO;
import com.sgcm.scgcm.dto.CitaResponseDTO;
import com.sgcm.scgcm.entity.*;
import com.sgcm.scgcm.repository.*;
import com.sgcm.scgcm.role.EstadoTurno;
import com.sgcm.scgcm.service.CitaService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class CitaServiceImpl implements CitaService {

    private final PacienteRepository pacienteRepository;
    private final EspecialidadRepository especialidadRepository;
    private final TurnoDisponibleRepository turnoDisponibleRepository;
    private final CitaRepository citaRepository;
    private final LogCitaRepository logCitaRepository;


    /**
     * Crea una nueva cita médica aplicando una serie de reglas de negocio y asegurando la concurrencia.
     * <p>
     * Este método orquesta la creación de una cita realizando las siguientes validaciones:
     * 1.  Verifica la existencia del paciente a través de su CI y teléfono.
     * 2.  Valida que la especialidad solicitada exista.
     * 3.  Busca un turno disponible para la especialidad y fecha dadas, bloqueando la fila a nivel de base de datos
     *     para evitar condiciones de carrera (`findAndLockByEspecialidadAndFecha`).
     * 4.  Asegura que no se puedan crear citas en fechas pasadas.
     * 5.  Impide que un paciente agende más de una cita para la misma especialidad en un lapso de 24 horas.
     * 6.  Limita a un máximo de 3 citas activas (estado "PENDIENTE") por paciente.
     * <p>
     * Si todas las validaciones son exitosas, crea la cita, descuenta una ficha del turno disponible
     * y registra un log de la operación. Toda la operación es transaccional.
     *
     * @param dto El objeto CitaRequestDTO con los datos para la creación de la cita.
     * @return Un CitaResponseDTO con la información de la cita creada.
     * @throws ResponseStatusException Si alguna de las validaciones de negocio falla.
     */
    @Transactional
    @Override
    public CitaResponseDTO create(@Valid CitaRequestDTO dto) {
        log.info("creando cita para el paciente de ci {} y telefono {}",dto.ci(),dto.telefono());

        Paciente paciente = pacienteRepository.findByCiAndTelefono(dto.ci(), dto.telefono())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,"ci o telefono incorrecto"));

        if (!especialidadRepository.existsById(dto.especialidadId())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"no existe esa especialidad");
        }
                log.info("creando cita para el paciente de ci {} y telefono {}",dto.ci(),dto.telefono());


        Especialidad especialidad = especialidadRepository.findById(dto.especialidadId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "no existe esa especialidad"));

        TurnoDisponible turno = turnoDisponibleRepository.findAndLockByEspecialidadAndFecha(especialidad,dto.fecha())
                .stream()
                .filter(t -> t.getFichasDisponibles() > 0)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,"no hay turnos disponibles"));

        if (!dto.fecha().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Las citas deben agendarse con al menos un día de antelación.");
        }

        if (citaRepository.existsByPacienteAndEspecialidadAndEstadoAndCreadoEnAfter(paciente, especialidad,
                EstadoTurno.PROGRAMADO, LocalDateTime.now().minusHours(24))){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"ya tienes una cita para esta especialidad en las ultimas 24 horas");
        }

        if (citaRepository.countByPacienteAndEstado(paciente, EstadoTurno.PROGRAMADO) >= 3){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"no puedes tener mas de 3 citas activas");
        }

        Cita cita = new Cita();
        cita.setPaciente(paciente);
        cita.setEspecialidad(especialidad);
        cita.setFecha(dto.fecha());
        cita.setHoraAproximada(null);
        cita.setEstado(EstadoTurno.PROGRAMADO);
        Cita saved = citaRepository.save(cita);

        turno.setFichasDisponibles(turno.getFichasDisponibles()-1);
        turnoDisponibleRepository.save(turno);

        LogCita log = new LogCita();
        log.setCita(saved);
        log.setAccion("CREADA");
        logCitaRepository.save(log);
    return CitaResponseDTO.fromEntity(saved);

    }

    @Override
    public CitaResponseDTO findByIdAndPaciente(Integer id, String ci, String telefono) {
        log.info("consultando cita para paciente ci:{}, telefono: {}",ci,telefono);

        Paciente paciente = pacienteRepository.findByCiAndTelefono(ci,telefono)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,"ci o telefono incorectos"));

        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"cita no encontrada"));

        if (!cita.getPaciente().getId().equals(paciente.getId())){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"no autorizado para ver las citas");
        }
        return CitaResponseDTO.fromEntity(cita);
    }

    @Transactional
    @Override
    public void cancel(Integer id, String ci, String telefono) {
        log.info("Iniciando cancelación de cita ID: {} para paciente con CI: {}", id, ci);

        Paciente paciente = pacienteRepository.findByCiAndTelefono(ci, telefono)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "CI o teléfono incorrectos"));

        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cita no encontrada"));

        if (!cita.getPaciente().getId().equals(paciente.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tiene permiso para cancelar esta cita");
        }

        if (cita.getEstado() != EstadoTurno.PROGRAMADO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solo se pueden cancelar citas con estado 'PROGRAMADO'.");
        }

        if (cita.getFecha().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pueden cancelar citas pasadas.");
        }

        // Actualizar estado de la cita
        cita.setEstado(EstadoTurno.CANCELADO);
        citaRepository.save(cita);

        // Liberar la ficha en el turno disponible
        TurnoDisponible turno = turnoDisponibleRepository.findAndLockByEspecialidadAndFecha(cita.getEspecialidad(), cita.getFecha())
                .stream()
                .findFirst()
                .orElseThrow(() -> {
                    log.error("INCONSISTENCIA: No se encontró TurnoDisponible para la cita cancelada ID {}", id);
                    return new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al procesar la cancelación.");
                });

        turno.setFichasDisponibles(turno.getFichasDisponibles() + 1);
        turnoDisponibleRepository.save(turno);

        // Registrar en el log
        LogCita logCancel = new LogCita();
        logCancel.setCita(cita);
        logCancel.setAccion("CANCELADA");
        logCitaRepository.save(logCancel);

        log.info("Cita ID {} cancelada exitosamente. Ficha liberada para el turno ID {}", id, turno.getId());
    }


}
