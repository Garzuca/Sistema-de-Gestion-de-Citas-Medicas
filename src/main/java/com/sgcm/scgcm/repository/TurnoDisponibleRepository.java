package com.sgcm.scgcm.repository;

import com.sgcm.scgcm.entity.Especialidad;
import com.sgcm.scgcm.entity.TurnoDisponible;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TurnoDisponibleRepository extends JpaRepository<TurnoDisponible, Integer> {

    boolean existsByEspecialidadAndFecha(Especialidad especialidad, LocalDate fecha);

    List<TurnoDisponible> findByEspecialidad(Especialidad especialidad);

    List<TurnoDisponible> findByFechaBetween(LocalDate startDate, LocalDate endDate);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TurnoDisponible t WHERE t.especialidad = :especialidad AND t.fecha = :fecha")
    List<TurnoDisponible> findAndLockByEspecialidadAndFecha(@Param("especialidad") Especialidad especialidad, @Param("fecha") LocalDate fecha);


}
