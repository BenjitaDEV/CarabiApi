package com.example.carabinerosapi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

// Progreso de lectura: qué usuario marcó como leído qué material
@Entity
@Table(
    name = "lecturas",
    uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "material_id"})
)
public class Lectura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    public Lectura() { }

    public Lectura(Long usuarioId, Long materialId) {
        this.usuarioId = usuarioId;
        this.materialId = materialId;
    }

    public Long getId() { return id; }
    public Long getUsuarioId() { return usuarioId; }
    public Long getMaterialId() { return materialId; }
}
