package com.example.carabinerosapi.controller;

import com.example.carabinerosapi.model.Lectura;
import com.example.carabinerosapi.repository.LecturaRepository;
import com.example.carabinerosapi.repository.MaterialRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// Progreso de lectura de cada usuario, guardado en el servidor
@RestController
@RequestMapping("/api/lecturas")
public class LecturaController {

    private final LecturaRepository lecturas;
    private final MaterialRepository materiales;

    public LecturaController(LecturaRepository lecturas, MaterialRepository materiales) {
        this.lecturas = lecturas;
        this.materiales = materiales;
    }

    // GET /api/lecturas  ->  ids de los materiales que el usuario ya leyó
    @GetMapping
    public List<Long> listar(@RequestAttribute("uid") Long uid) {
        return lecturas.findByUsuarioId(uid).stream().map(Lectura::getMaterialId).toList();
    }

    // PUT /api/lecturas/{materialId}  ->  marcar como leído (si ya estaba marcado, no pasa nada)
    @PutMapping("/{materialId}")
    public ResponseEntity<Void> marcar(@RequestAttribute("uid") Long uid, @PathVariable Long materialId) {
        if (!materiales.existsById(materialId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Material no encontrado");
        }
        if (lecturas.findByUsuarioIdAndMaterialId(uid, materialId).isEmpty()) {
            lecturas.save(new Lectura(uid, materialId));
        }
        return ResponseEntity.noContent().build();
    }

    // DELETE /api/lecturas/{materialId}  ->  desmarcar (si no estaba marcado, no pasa nada)
    @DeleteMapping("/{materialId}")
    public ResponseEntity<Void> desmarcar(@RequestAttribute("uid") Long uid, @PathVariable Long materialId) {
        lecturas.findByUsuarioIdAndMaterialId(uid, materialId).ifPresent(lecturas::delete);
        return ResponseEntity.noContent().build();
    }
}
