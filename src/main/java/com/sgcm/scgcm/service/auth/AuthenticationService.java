package com.sgcm.scgcm.service.auth;


import com.sgcm.scgcm.dto.AuthResponseDTO;
import com.sgcm.scgcm.dto.LoginRequestDTO;
import com.sgcm.scgcm.dto.RegisterRequestDTO;
import com.sgcm.scgcm.entity.UsuarioSistema;
import com.sgcm.scgcm.repository.UsuarioSistemaRepository;
import com.sgcm.scgcm.security.UserDetailsImpl;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AuthenticationService {

    private final UsuarioSistemaRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public String register(RegisterRequestDTO request){
        if (usuarioRepository.existsByUsername(request.username())){
            throw new RuntimeException("el usuario ya existe");
        }
        
        String encodedPassword = passwordEncoder.encode(request.password());
        log.info("Registrando usuario: {}. Contraseña en texto plano: {}. Hash: {}", request.username(), request.password(), encodedPassword);

        //crear nuevo usuario
        UsuarioSistema usuario = UsuarioSistema.builder()
                .username(request.username())
                .password(encodedPassword)
                .rol(request.rol())
                .build();

        UsuarioSistema savedUser = usuarioRepository.save(usuario);

        return "Usuario creado exitosamente";
    }
    public AuthResponseDTO authenticate(LoginRequestDTO request){
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        UsuarioSistema usuario = usuarioRepository.findByUsername(request.username())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        UserDetailsImpl userDetails = new UserDetailsImpl(usuario);
        String jwtToken = jwtService.generateToken(userDetails);

        return new AuthResponseDTO(
                jwtToken,
                usuario.getUsername(),
                usuario.getRol().name(),
                usuario.getId(),
                "login exitoso"
        );
    }
}
