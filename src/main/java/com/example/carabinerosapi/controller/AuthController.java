package com.example.carabinerosapi.controller;

import com.example.carabinerosapi.dto.Dtos.AuthResponse;
import com.example.carabinerosapi.dto.Dtos.LoginRequest;
import com.example.carabinerosapi.dto.Dtos.RegistroRequest;
import com.example.carabinerosapi.model.Usuario;
import com.example.carabinerosapi.repository.UsuarioRepository;
import com.example.carabinerosapi.security.JwtService;
import com.example.carabinerosapi.security.Roles;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioRepository usuarios;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(UsuarioRepository usuarios, JwtService jwtService) {
        this.usuarios = usuarios;
        this.jwtService = jwtService;
    }

    // GET /api/auth/ping  ->  "ok". Sirve para comprobar (o despertar) el servidor desde el navegador
    @GetMapping("/ping")
    public String ping() {
        return "ok";
    }

    // POST /api/auth/registro  ->  201 sin cuerpo
    @PostMapping("/registro")
    public ResponseEntity<Void> registro(@RequestBody RegistroRequest solicitud) {
        if (vacio(solicitud.usuario()) || vacio(solicitud.clave())
                || vacio(solicitud.nombreCompleto()) || vacio(solicitud.rol())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Faltan datos obligatorios");
        }

        String rol = solicitud.rol().trim().toUpperCase();
        if (!rol.equals(Roles.ESTUDIANTE) && !rol.equals(Roles.DOCENTE)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rol inválido");
        }
        if (solicitud.clave().length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La contraseña debe tener al menos 8 caracteres");
        }

        String identificador = solicitud.usuario().trim();
        if (usuarios.existsByUsuarioIgnoreCase(identificador)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario ya está registrado");
        }

        Usuario nuevo = new Usuario();
        nuevo.setUsuario(identificador);
        nuevo.setClaveHash(encoder.encode(solicitud.clave()));
        nuevo.setNombreCompleto(solicitud.nombreCompleto().trim());
        nuevo.setRol(rol);
        nuevo.setAsignatura(solicitud.asignatura() == null ? "" : solicitud.asignatura().trim());
        usuarios.save(nuevo);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // POST /api/auth/login  ->  200 con el token y los datos del usuario
    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest solicitud) {
        if (vacio(solicitud.usuario()) || vacio(solicitud.clave())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas");
        }

        Usuario usuario = usuarios.findByUsuarioIgnoreCase(solicitud.usuario().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas"));

        if (!encoder.matches(solicitud.clave(), usuario.getClaveHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas");
        }

        return new AuthResponse(
                jwtService.generar(usuario),
                usuario.getId(),
                usuario.getUsuario(),
                usuario.getNombreCompleto(),
                usuario.getRol(),
                usuario.getAsignatura() == null ? "" : usuario.getAsignatura()
        );
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
