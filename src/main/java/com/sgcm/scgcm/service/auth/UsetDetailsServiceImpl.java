package com.sgcm.scgcm.service.auth;

import com.sgcm.scgcm.entity.UsuarioSistema;
import com.sgcm.scgcm.repository.UsuarioSistemaRepository;
import com.sgcm.scgcm.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class UsetDetailsServiceImpl implements UserDetailsService {

    private final UsuarioSistemaRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UsuarioSistema usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("usuario no encontrado: "+ username));
        return new UserDetailsImpl(usuario);
    }
}
