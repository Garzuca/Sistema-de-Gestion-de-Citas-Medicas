package com.sgcm.scgcm.repository;

import com.sgcm.scgcm.entity.Cita;
import com.sgcm.scgcm.entity.Especialidad;
import com.sgcm.scgcm.entity.Paciente;
import com.sgcm.scgcm.role.EstadoTurno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CitaRepository extends JpaRepository<Cita,Integer> {

    boolean existsByPacienteIdAndFechaAfter(Integer pacienteId, LocalDate fecha);
    Optional<Cita> findTopByPacienteIdOrderByCreadoEnDesc(Integer pacienteId);
    // para las citas
    List<Cita> findByPacienteId(Integer pacienteId);
    boolean existsByPacienteAndEspecialidadAndEstadoAndCreadoEnAfter(Paciente paciente, Especialidad especialidad, EstadoTurno estado, LocalDateTime time);
    long countByPacienteAndEstado(Paciente paciente, EstadoTurno estado);
}
