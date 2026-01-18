package com.sgcm.scgcm.controller;

import com.sgcm.scgcm.dto.medicoDTO.MedicoDTO;
import com.sgcm.scgcm.service.MedicoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/api/admin/medicos")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Gestión de Médicos (Admin)", description = "Endpoints para la administración de médicos.")
@SecurityRequirement(name = "bearerAuth")
public class MedicoController {

    private final MedicoService medicoService;

    /**
     * Obtiene una lista de todos los médicos registrados.
     *
     * @return Un ResponseEntity con la lista de médicos.
     */
    @GetMapping
    @Operation(summary = "Listar todos los médicos", description = "Devuelve una lista de todos los médicos registrados en el sistema.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de médicos obtenida con éxito"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<List<MedicoDTO>> findAll(){
        log.info("recibiendo todos lo medicos");

        return ResponseEntity.ok(medicoService.findAll());
    }

    /**
     * Busca y devuelve un médico por su ID.
     *
     * @param id El ID del médico.
     * @return Un ResponseEntity con el médico encontrado.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener médico por ID", description = "Busca y devuelve un médico específico por su ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Médico encontrado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Médico no encontrado")
    })
     public ResponseEntity<MedicoDTO> getById(@PathVariable Integer id){
        log.info("buscando a un medico por su id");

        return ResponseEntity.ok(medicoService.findById(id));
    }

    /**
     * Obtiene una lista de médicos filtrados por su especialidad.
     *
     * @param especialidadId El ID de la especialidad.
     * @return Un ResponseEntity con la lista de médicos de esa especialidad.
     */
    @GetMapping("/especialidad/{especialidadId}")
    @Operation(summary = "Listar médicos por especialidad", description = "Devuelve una lista de médicos que pertenecen a una especialidad específica.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Médicos encontrados"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Especialidad no encontrada")
    })
    public ResponseEntity<List<MedicoDTO>> getByEspecialidad(@PathVariable Integer especialidadId){
        log.info("solicitud para mostra a los medicos por especialidad");

        return ResponseEntity.ok(medicoService.findByEspecialidadId(especialidadId));
    }

    /**
     * Crea un nuevo médico en el sistema.
     *
     * @param dto DTO con la información del nuevo médico.
     * @return Un ResponseEntity con el médico creado.
     */
    @PostMapping
    @Operation(summary = "Crear un nuevo médico", description = "Registra un nuevo médico en el sistema y lo asocia a una especialidad.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Médico creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o el nombre del médico ya existe"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<MedicoDTO> create(@Valid @RequestBody MedicoDTO dto){
        log.info("solicitud para crear medico");

        return ResponseEntity.ok(medicoService.create(dto));
    }

    /**
     * Actualiza la información de un médico existente.
     *
     * @param id El ID del médico a actualizar.
     * @param dto DTO con los nuevos datos del médico.
     * @return Un ResponseEntity con el médico actualizado.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un médico", description = "Actualiza los datos de un médico existente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Médico actualizado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Médico no encontrado")
    })
    public ResponseEntity<MedicoDTO> update(@PathVariable Integer id, @Valid @RequestBody MedicoDTO dto){
        log.info("actualizando informacion de un medico");
        return ResponseEntity.ok(medicoService.update(id,dto));
    }

    /**
     * Actualiza únicamente la especialidad de un médico.
     *
     * @param id El ID del médico.
     * @param especialidadId El nuevo ID de la especialidad.
     * @return Un ResponseEntity con el médico y su nueva especialidad.
     */
    @PatchMapping("/{id}/especialidad")
    @Operation(summary = "Actualizar especialidad de un médico", description = "Permite cambiar o asignar la especialidad de un médico existente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Especialidad del médico actualizada"),
            @ApiResponse(responseCode = "400", description = "ID de especialidad inválido"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Médico o especialidad no encontrados")
    })
    public ResponseEntity<MedicoDTO> updateEspecialidad(@PathVariable Integer id, @RequestBody Integer especialidadId){
        log.info("solicitud para actualizar especialidad de medico");
        return ResponseEntity.ok(medicoService.updateEspecialidad(id,especialidadId));
    }


    /**
     * Deshabilita un médico en el sistema.
     *
     * @param id El ID del médico a deshabilitar.
     * @return Un ResponseEntity sin contenido.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Deshabilitar un médico", description = "Marca a un médico como inactivo en el sistema.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Médico deshabilitado exitosamente"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Médico no encontrado")
    })
    public ResponseEntity<Void> disable(@PathVariable Integer id) {
        log.info("Solicitud para deshabilitar médico con ID: {}", id);
        medicoService.disable(id);
        return ResponseEntity.noContent().build();
    }
}
