package com.sgcm.scgcm.repository;

import com.sgcm.scgcm.entity.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente,Integer> {
    Optional<Paciente> findByCiAndTelefono(String ci,String telefono);
    //cosas para el admin
    boolean existsByCi(String ci);
    boolean existsByTelefono(String telefono);
    Optional<Paciente> findByCi(String ci);
    List<Paciente> findByNombreContainingIgnoreCase(String nombre);
}
