package com.sgcm.scgcm.repository;

import com.sgcm.scgcm.entity.UsuarioSistema;
import com.sgcm.scgcm.role.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioSistemaRepository extends JpaRepository<UsuarioSistema,Long> {
    Optional<UsuarioSistema> findByUsername(String username);
    boolean existsByUsername(String username);
    List<UsuarioSistema> findByRol(Rol rol);
}
