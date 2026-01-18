package com.sgcm.scgcm.controller;


import com.sgcm.scgcm.dto.PacienteDTO;
import com.sgcm.scgcm.entity.Paciente;
import com.sgcm.scgcm.service.PacienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/paciente")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class PacienteController {

    private final PacienteService pacienteService;

    @PostMapping
    public ResponseEntity<PacienteDTO.PacienteResponseDTO> crearPaciente(@RequestBody @Valid PacienteDTO.CreateUpdatePacienteDTO paciente){
        return ResponseEntity.status(HttpStatus.CREATED).body(pacienteService.crearPaciente(paciente));
    }

    @GetMapping
    public ResponseEntity<List<PacienteDTO.PacienteResponseDTO>> listarPacientes(){
        return ResponseEntity.status(HttpStatus.OK).body(pacienteService.listarPacientes());
    }

    @PutMapping("/{id}")
    public ResponseEntity<PacienteDTO.PacienteResponseDTO>
    actualizarPaciente(@PathVariable Integer id, @RequestBody @Valid PacienteDTO.CreateUpdatePacienteDTO paciente){
        return ResponseEntity.status(HttpStatus.OK).body(pacienteService.actualizarPaciente(id,paciente));
    }

    @GetMapping("/ci/{ci}")
    public ResponseEntity<PacienteDTO.PacienteResponseDTO> pacienteCi(@PathVariable String ci){
        return ResponseEntity.status(HttpStatus.OK).body(pacienteService.obtenerPacientePorCi(ci));
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<PacienteDTO.PacienteResponseDTO> pacienteId(@PathVariable Integer id){
        return ResponseEntity.status(HttpStatus.OK).body(pacienteService.obtenerPacientePorId(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarPaciente(@PathVariable Integer id){
        pacienteService.eliminarPacientePorId(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
