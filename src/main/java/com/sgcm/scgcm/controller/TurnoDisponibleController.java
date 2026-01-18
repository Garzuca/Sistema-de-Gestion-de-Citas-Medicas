package com.sgcm.scgcm.controller;

import com.sgcm.scgcm.dto.turnosDisponibleDTO.TurnoDisponibleDTO;
import com.sgcm.scgcm.service.TurnoDisponibleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/admin/turnos")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Gestión de Turnos (Admin)", description = "Endpoints para la administración de turnos disponibles.")
@SecurityRequirement(name = "bearerAuth")
public class TurnoDisponibleController {

    private final TurnoDisponibleService service;

    @GetMapping
    @Operation(summary = "Listar todos los turnos", description = "Devuelve una lista de todos los turnos disponibles registrados.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de turnos obtenida con éxito"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<List<TurnoDisponibleDTO>> getAll() {
        log.info("Solicitud para listar todos los turnos");
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener turno por ID", description = "Busca y devuelve un turno específico por su ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Turno encontrado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Turno no encontrado")
    })
    public ResponseEntity<TurnoDisponibleDTO> getById(@PathVariable Integer id) {
        log.info("Solicitud para obtener turno con ID: {}", id);
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/especialidad/{especialidadId}")
    @Operation(summary = "Listar turnos por especialidad", description = "Devuelve los turnos disponibles para una especialidad específica.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Turnos encontrados"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Especialidad no encontrada")
    })
    public ResponseEntity<List<TurnoDisponibleDTO>> getByEspecialidad(@PathVariable Integer especialidadId) {
        log.info("Solicitud para listar turnos por especialidad ID: {}", especialidadId);
        return ResponseEntity.ok(service.findByEspecialidadId(especialidadId));
    }

    @GetMapping("/fecha")
    @Operation(summary = "Listar turnos por rango de fechas", description = "Devuelve los turnos disponibles dentro de un rango de fechas.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Turnos encontrados"),
            @ApiResponse(responseCode = "400", description = "La fecha de inicio no puede ser posterior a la de fin"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<List<TurnoDisponibleDTO>> getByFechaRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate
    ) {
        log.info("Solicitud para listar turnos entre fechas: {} y {}", startDate, endDate);
        return ResponseEntity.ok(service.findByFechaRange(startDate, endDate));
    }

    @PostMapping
    @Operation(summary = "Crear un nuevo turno", description = "Crea un nuevo turno disponible para una especialidad en una fecha específica.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Turno creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o ya existe un turno para esa especialidad y fecha"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<TurnoDisponibleDTO> create(@Valid @RequestBody TurnoDisponibleDTO dto) {
        log.info("Solicitud para crear turno para especialidad ID: {} y fecha: {}", dto.especialidadId(), dto.fecha());
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un turno", description = "Actualiza los datos de un turno disponible existente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Turno actualizado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Turno no encontrado")
    })
    public ResponseEntity<TurnoDisponibleDTO> update(@PathVariable Integer id, @Valid @RequestBody TurnoDisponibleDTO dto) {
        log.info("Solicitud para actualizar turno con ID: {}", id);
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar un turno", description = "Marca un turno como inactivo, efectivamente cancelándolo.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Turno cancelado exitosamente"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Turno no encontrado")
    })
    public ResponseEntity<Void> cancel(@PathVariable Integer id) {
        log.info("Solicitud para cancelar turno con ID: {}", id);
        service.cancel(id);
        return ResponseEntity.noContent().build();
    }
}
