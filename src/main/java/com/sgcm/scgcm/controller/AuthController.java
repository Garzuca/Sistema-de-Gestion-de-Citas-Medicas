package com.sgcm.scgcm.controller;

import com.sgcm.scgcm.dto.AuthResponseDTO;
import com.sgcm.scgcm.dto.LoginRequestDTO;
import com.sgcm.scgcm.dto.RegisterRequestDTO;
import com.sgcm.scgcm.service.auth.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Endpoints para el registro y la autenticación de usuarios.")
public class AuthController {

    private final AuthenticationService authService;

    /**
     * Registra un nuevo usuario en el sistema con el rol de PACIENTE.
     *
     * @param request DTO con la información de registro del usuario.
     * @return Un ResponseEntity con un mensaje de éxito.
     */
    @PostMapping("/register")
    @Operation(summary = "Registrar un nuevo usuario", description = "Crea una nueva cuenta de usuario en el sistema.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario registrado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o el usuario ya existe")
    })
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequestDTO request){
        return ResponseEntity.ok(authService.register(request));
    }

    /**
     * Autentica a un usuario existente y devuelve un token JWT si las credenciales son válidas.
     *
     * @param request DTO con el username y password.
     * @return Un ResponseEntity que contiene el token JWT.
     */
    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Autentica a un usuario con sus credenciales y devuelve un token JWT.", security = {})
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Autenticación exitosa"),
            @ApiResponse(responseCode = "401", description = "Credenciales incorrectas")
    })
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request){
        return ResponseEntity.ok(authService.authenticate(request));
    }

    /**@GetMapping("validation")
    public ResponseEntity<Map<String, Object>> validateTOken(HttpServletRequest request){
    }*/
    //revisar luego
}

