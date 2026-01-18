package com.sgcm.scgcm.controller;

import com.sgcm.scgcm.dto.Especialidad.EspecialidadDTO;
import com.sgcm.scgcm.service.EspecialidadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequiredArgsConstructor
@Tag(name = "Gestión de Especialidades (Admin)", description = "Endpoints para la administración de especialidades médicas.")
@RequestMapping("/api/admin/especialidades")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
public class EspecialidadController {

    private final EspecialidadService especialidadService;


    /**
     * Obtiene una lista de todas las especialidades, incluyendo activas e inactivas.
     *
     * @return Un ResponseEntity con la lista completa de especialidades.
     */
    @GetMapping
    @Operation(summary = "Listar todas las especialidades", description = "Devuelve una lista de todas las especialidades, incluyendo activas e inactivas.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de especialidades obtenida con éxito"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado. Se requiere rol de ADMIN")
    })
    public ResponseEntity<List<EspecialidadDTO>> getAll(){
        log.info("solicitando todas las especialidades");

        return ResponseEntity.ok(especialidadService.findAll());
    }

    /**
     * Busca y devuelve una especialidad por su ID.
     *
     * @param id El ID de la especialidad a buscar.
     * @return Un ResponseEntity con la especialidad encontrada.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener especialidad por ID", description = "Busca y devuelve una especialidad específica por su ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Especialidad encontrada"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Especialidad no encontrada")
    })
    public ResponseEntity<EspecialidadDTO> getById(@PathVariable Integer id){
        log.info("solicitando la especialidad por su id");

        return ResponseEntity.ok(especialidadService.findById(id));
    }

    /**
     * Crea una nueva especialidad.
     *
     * @param dto DTO con la información de la nueva especialidad.
     * @return Un ResponseEntity con la especialidad creada.
     */
    @PostMapping
    @Operation(summary = "Crear una nueva especialidad", description = "Crea una nueva especialidad médica en el sistema.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Especialidad creada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o el nombre de la especialidad ya existe"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<EspecialidadDTO> create(@RequestBody EspecialidadDTO dto){
        log.info("creando una nueva especialidad");
         return ResponseEntity.ok(especialidadService.create(dto));
    }

    /**
     * Actualiza una especialidad existente.
     *
     * @param dto DTO con los datos a actualizar.
     * @param id El ID de la especialidad a actualizar.
     * @return Un ResponseEntity con la especialidad actualizada.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar una especialidad", description = "Actualiza el nombre o el estado de una especialidad existente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Especialidad actualizada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o el nombre de la especialidad ya existe"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Especialidad no encontrada")
    })
    public ResponseEntity<EspecialidadDTO> update(@RequestBody EspecialidadDTO dto, @PathVariable Integer id){
        log.info("actualizando la especialidad: {}",dto.nombre());

        return ResponseEntity.ok(especialidadService.update(id,dto));
    }

    /**
     * Deshabilita una especialidad, marcándola como inactiva.
     *
     * @param id El ID de la especialidad a deshabilitar.
     * @return Un ResponseEntity sin contenido.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Deshabilitar una especialidad", description = "Marca una especialidad como inactiva en el sistema.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Especialidad deshabilitada exitosamente"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Especialidad no encontrada")
    })
    public ResponseEntity<Void> disable(@PathVariable Integer id){
        log.info("deshabilitando una especialidad de id: {}",id);
        especialidadService.disable(id);
        return ResponseEntity.noContent().build();
    }
}
