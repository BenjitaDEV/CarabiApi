package com.example.carabinerosapi.repository;

import com.example.carabinerosapi.model.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    List<Consulta> findAllByOrderByIdAsc();

    List<Consulta> findByEstudianteIdOrderByIdAsc(Long estudianteId);
}
