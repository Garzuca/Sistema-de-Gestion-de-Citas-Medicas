package com.sgcm.scgcm.service.serviceImpl;

import com.sgcm.scgcm.dto.PacienteDTO;
import com.sgcm.scgcm.entity.Paciente;
import com.sgcm.scgcm.repository.PacienteRepository;
import com.sgcm.scgcm.service.PacienteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class PacienteServiceImpl implements PacienteService {
    private final PacienteRepository pacienteRepository;


    @Transactional(readOnly = true)
    @Override
    public List<PacienteDTO.PacienteResponseDTO> listarPacientes() {
        log.info("listando a todos los pacientes con sus datos");
        return pacienteRepository.findAll().stream()
                .map(PacienteDTO.PacienteResponseDTO::fromEntity)
                .toList();
    }


    @Override
    public PacienteDTO.PacienteResponseDTO crearPaciente(PacienteDTO.CreateUpdatePacienteDTO paciente) {
        if (pacienteRepository.existsByCi(paciente.ci())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El CI ya existe, use uno distinto por favor");
        }
        Paciente nuevoPaciente = paciente.toEntity();

        return PacienteDTO.PacienteResponseDTO.fromEntity(pacienteRepository.save(nuevoPaciente));
    }

    @Override
    public PacienteDTO.PacienteResponseDTO actualizarPaciente(Integer id, PacienteDTO.CreateUpdatePacienteDTO dto) {
        Paciente paciente = pacienteRepository.findById(id).
                orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe un paciente con ese ID: "+id));

        paciente.setCi(dto.ci());
        paciente.setNombre(dto.nombre());
        paciente.setTelefono(dto.telefono());

        return PacienteDTO.PacienteResponseDTO.fromEntity(pacienteRepository.save(paciente));
    }

    @Transactional(readOnly = true)
    @Override
    public PacienteDTO.PacienteResponseDTO obtenerPacientePorCi(String ci) {
        Paciente paciente = pacienteRepository.findByCi(ci).
                orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"no se encontro a ese paciente con ese ci"));
        return PacienteDTO.PacienteResponseDTO.fromEntity(paciente);
    }

    @Transactional(readOnly = true)
    @Override
    public PacienteDTO.PacienteResponseDTO obtenerPacientePorId(Integer id) {
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"No existe ese paciente con ese id"));

        return PacienteDTO.PacienteResponseDTO.fromEntity(paciente);
    }

    @Override
    public void eliminarPacientePorId(Integer id) {
        Paciente paciente = pacienteRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND," no existe ese paciente"));
        pacienteRepository.deleteById(id);
    }
}
