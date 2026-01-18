package com.sgcm.scgcm.controller;

import com.sgcm.scgcm.dto.CitaRequestDTO;
import com.sgcm.scgcm.dto.CitaResponseDTO;
import com.sgcm.scgcm.dto.Especialidad.EspecialidadDTO;
import com.sgcm.scgcm.dto.turnosDisponibleDTO.TurnoDisponibleSimpleDTO;
import com.sgcm.scgcm.service.CitaService;
import com.sgcm.scgcm.service.EspecialidadService;
import com.sgcm.scgcm.service.TurnoDisponibleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cita")
@Slf4j
@Tag(name = "Gestión de Citas (Pública)", description = "Endpoints para la creación y consulta de citas por parte de los pacientes.")
public class CitaController {

    private final CitaService citaService;
    private final EspecialidadService especialidadService;
    private final TurnoDisponibleService turnoService;

    /**
     * Obtiene una lista de todas las especialidades médicas activas.
     *
     * @return Un ResponseEntity con la lista de especialidades.
     */
    @GetMapping("/especialidades")
    @Operation(summary = "Listar especialidades activas", description = "Devuelve una lista de todas las especialidades médicas que se encuentran activas.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de especialidades obtenida con éxito")
    })
    public ResponseEntity<List<EspecialidadDTO>> getEspecialidades(){
        log.info("solicitud para listar especialidades");

        return ResponseEntity.ok(especialidadService.findAll()
                .stream()
                .filter(EspecialidadDTO::activa)
                .toList());
    }

    /**
     * Obtiene los turnos disponibles para una especialidad.
     * Si se proporciona una fecha, filtra los turnos para esa fecha específica.
     *
     * @param especialidadId El ID de la especialidad.
     * @param fecha (Opcional) La fecha para la cual se buscan los turnos.
     * @return Un ResponseEntity con la lista de turnos disponibles.
     */
    @GetMapping("/turnos/disponibles")
    @Operation(summary = "Consultar turnos disponibles", description = "Obtiene los turnos disponibles para una especialidad. Si se proporciona una fecha, filtra los turnos para ese día.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Turnos disponibles encontrados"),
            @ApiResponse(responseCode = "404", description = "Especialidad no encontrada")
    })
    public ResponseEntity<List<TurnoDisponibleSimpleDTO>> getTurnosDisponibles(
            @Parameter(description = "ID de la especialidad a consultar", required = true) @RequestParam Integer especialidadId,
            @Parameter(description = "Fecha específica para consultar turnos (formato YYYY-MM-DD)") @RequestParam(required = false)LocalDate fecha
            ){
        log.info("solicitud para listar turnos disponibles para especialidad: {}",especialidadId);

        if (fecha != null){
            return ResponseEntity.ok(turnoService.findDisponibles(especialidadId,fecha));
        }
        return ResponseEntity.ok(turnoService.findDisponiblesByEspecialidad(especialidadId));
    }

    /**
     * Crea una nueva cita para un paciente.
     *
     * @param dto DTO con la información para crear la cita.
     * @return Un ResponseEntity con los detalles de la cita creada.
     */
    @PostMapping("/citas")
    @Operation(summary = "Crear una nueva cita", description = "Registra una nueva cita para un paciente en un turno disponible.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Cita creada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos incorrectos, no hay turnos disponibles, o se violó una regla de negocio (ej. límite de citas)")
    })
    public ResponseEntity<CitaResponseDTO> createCita(@Valid @RequestBody CitaRequestDTO dto){
        log.info("solicitud ara crear cita para paciente de ci: {} y telefono: {}",dto.ci(),dto.telefono());
        return ResponseEntity.status(HttpStatus.CREATED).body(citaService.create(dto));
    }

    /**
     * Busca y devuelve una cita específica por su ID, validando que pertenezca al paciente solicitante.
     *
     * @param id El ID de la cita.
     * @param ci El CI del paciente.
     * @param telefono El teléfono del paciente.
     * @return Un ResponseEntity con los detalles de la cita.
     */
    @GetMapping("/citas/{id}")
    @Operation(summary = "Consultar una cita por ID", description = "Busca una cita específica, validando la identidad del paciente con su CI y teléfono.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cita encontrada"),
            @ApiResponse(responseCode = "400", description = "CI o teléfono incorrectos"),
            @ApiResponse(responseCode = "403", description = "La cita no pertenece al paciente especificado"),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada")
    })
    public ResponseEntity<CitaResponseDTO> getCitaById(
            @Parameter(description = "ID de la cita a consultar", required = true) @PathVariable Integer id,
            @Parameter(description = "Cédula de Identidad del paciente", required = true) @RequestParam String ci,
            @Parameter(description = "Número de teléfono del paciente", required = true) @RequestParam String telefono
    ) {
        log.info("Solicitud para consultar cita con ID: {} para CI: {}", id, ci);
        return ResponseEntity.ok(citaService.findByIdAndPaciente(id, ci, telefono));
    }

    @PostMapping("/citas/{id}/cancelar")
    @Operation(summary = "Cancelar una cita", description = "Permite a un paciente cancelar una cita pendiente, liberando la ficha correspondiente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Cita cancelada exitosamente"),
            @ApiResponse(responseCode = "400", description = "CI o teléfono incorrectos, o la cita no puede ser cancelada (ej. ya pasó o no está pendiente)"),
            @ApiResponse(responseCode = "403", description = "La cita no pertenece al paciente especificado"),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada")
    })
    public ResponseEntity<Void> cancelCita(
            @Parameter(description = "ID de la cita a cancelar", required = true) @PathVariable Integer id,
            @Parameter(description = "Cédula de Identidad del paciente para validación", required = true) @RequestParam String ci,
            @Parameter(description = "Número de teléfono del paciente para validación", required = true) @RequestParam String telefono
    ) {
        log.info("Solicitud para cancelar cita con ID: {} para CI: {}", id, ci);
        citaService.cancel(id, ci, telefono);
        return ResponseEntity.noContent().build();
    }


}
