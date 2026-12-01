package com.example.carabinerosapi.controller;

import com.example.carabinerosapi.dto.Dtos.MaterialRequest;
import com.example.carabinerosapi.dto.Dtos.MaterialResponse;
import com.example.carabinerosapi.model.Material;
import com.example.carabinerosapi.repository.MaterialRepository;
import com.example.carabinerosapi.security.Roles;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/materiales")
public class MaterialController {

    private final MaterialRepository materiales;

    public MaterialController(MaterialRepository materiales) {
        this.materiales = materiales;
    }

    // GET /api/materiales  ->  todos los materiales
    @GetMapping
    public List<MaterialResponse> listar() {
        return materiales.findAll(Sort.by("id")).stream().map(MaterialController::aRespuesta).toList();
    }

    // POST /api/materiales  ->  solo DOCENTE
    @PostMapping
    public ResponseEntity<MaterialResponse> crear(@RequestAttribute("rol") String rol,
                                                  @RequestBody MaterialRequest solicitud) {
        Roles.exigir(rol, Roles.DOCENTE);

        if (vacio(solicitud.asignatura()) || vacio(solicitud.unidad())
                || vacio(solicitud.titulo()) || vacio(solicitud.tipo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Faltan datos del material");
        }

        Material guardado = materiales.save(new Material(
                solicitud.asignatura().trim(),
                solicitud.unidad().trim(),
                solicitud.titulo().trim(),
                solicitud.tipo().trim()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(aRespuesta(guardado));
    }

    private static MaterialResponse aRespuesta(Material m) {
        return new MaterialResponse(m.getId(), m.getAsignatura(), m.getUnidad(), m.getTitulo(), m.getTipo());
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
