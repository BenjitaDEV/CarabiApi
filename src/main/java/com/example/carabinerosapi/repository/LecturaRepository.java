package com.example.carabinerosapi.repository;

import com.example.carabinerosapi.model.Lectura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LecturaRepository extends JpaRepository<Lectura, Long> {

    List<Lectura> findByUsuarioId(Long usuarioId);

    Optional<Lectura> findByUsuarioIdAndMaterialId(Long usuarioId, Long materialId);
}
