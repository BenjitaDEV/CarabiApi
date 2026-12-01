package com.example.carabinerosapi.controller;

import com.example.carabinerosapi.dto.Dtos.ConsultaRequest;
import com.example.carabinerosapi.dto.Dtos.ConsultaResponse;
import com.example.carabinerosapi.dto.Dtos.RespuestaRequest;
import com.example.carabinerosapi.model.Consulta;
import com.example.carabinerosapi.model.Usuario;
import com.example.carabinerosapi.repository.ConsultaRepository;
import com.example.carabinerosapi.repository.UsuarioRepository;
import com.example.carabinerosapi.security.Roles;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/consultas")
public class ConsultaController {

    private final ConsultaRepository consultas;
    private final UsuarioRepository usuarios;

    public ConsultaController(ConsultaRepository consultas, UsuarioRepository usuarios) {
        this.consultas = consultas;
        this.usuarios = usuarios;
    }

    // GET /api/consultas  ->  el estudiante ve las suyas; el docente ve todas
    @GetMapping
    public List<ConsultaResponse> listar(@RequestAttribute("uid") Long uid,
                                         @RequestAttribute("rol") String rol) {
        List<Consulta> lista = Roles.DOCENTE.equals(rol)
                ? consultas.findAllByOrderByIdAsc()
                : consultas.findByEstudianteIdOrderByIdAsc(uid);
        return lista.stream().map(ConsultaController::aRespuesta).toList();
    }

    // POST /api/consultas  ->  solo ESTUDIANTE. El nombre sale de su sesión.
    @PostMapping
    public ResponseEntity<ConsultaResponse> crear(@RequestAttribute("uid") Long uid,
                                                  @RequestAttribute("rol") String rol,
                                                  @RequestBody ConsultaRequest solicitud) {
        Roles.exigir(rol, Roles.ESTUDIANTE);

        if (vacio(solicitud.asignatura()) || vacio(solicitud.asunto()) || vacio(solicitud.mensaje())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Faltan datos de la consulta");
        }

        Usuario estudiante = usuarios.findById(uid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));

        Consulta nueva = new Consulta();
        nueva.setEstudianteId(estudiante.getId());
        nueva.setEstudianteNombre(estudiante.getNombreCompleto());
        nueva.setAsignatura(solicitud.asignatura().trim());
        nueva.setUnidad(solicitud.unidad() == null ? "" : solicitud.unidad().trim());
        nueva.setAsunto(solicitud.asunto().trim());
        nueva.setMensaje(solicitud.mensaje().trim());
        nueva.setEstado("Pendiente");

        return ResponseEntity.status(HttpStatus.CREATED).body(aRespuesta(consultas.save(nueva)));
    }

    // PUT /api/consultas/{id}/respuesta  ->  solo DOCENTE
    @PutMapping("/{id}/respuesta")
    public ConsultaResponse responder(@RequestAttribute("rol") String rol,
                                      @PathVariable Long id,
                                      @RequestBody RespuestaRequest solicitud) {
        Roles.exigir(rol, Roles.DOCENTE);

        if (vacio(solicitud.respuesta())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La respuesta no puede estar vacía");
        }

        Consulta consulta = consultas.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consulta no encontrada"));

        consulta.setRespuesta(solicitud.respuesta().trim());
        consulta.setEstado("Respondido");
        return aRespuesta(consultas.save(consulta));
    }

    private static ConsultaResponse aRespuesta(Consulta c) {
        return new ConsultaResponse(c.getId(), c.getEstudianteNombre(), c.getAsignatura(), c.getUnidad(),
                c.getAsunto(), c.getMensaje(), c.getRespuesta(), c.getEstado());
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
