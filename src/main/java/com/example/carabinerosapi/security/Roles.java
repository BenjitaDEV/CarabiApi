package com.example.carabinerosapi.security;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class Roles {

    public static final String ESTUDIANTE = "ESTUDIANTE";
    public static final String DOCENTE = "DOCENTE";

    private Roles() { }

    // Responde 403 si el usuario autenticado no tiene el rol requerido
    public static void exigir(String rolActual, String rolRequerido) {
        if (!rolRequerido.equals(rolActual)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Esta acción es solo para el rol " + rolRequerido);
        }
    }
}
