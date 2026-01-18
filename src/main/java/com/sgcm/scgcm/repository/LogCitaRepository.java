package com.sgcm.scgcm.repository;

import com.sgcm.scgcm.entity.LogCita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LogCitaRepository extends JpaRepository<LogCita, Integer> {
}
