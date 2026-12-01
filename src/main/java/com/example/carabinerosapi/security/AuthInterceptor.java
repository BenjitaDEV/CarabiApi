package com.example.carabinerosapi.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

// Exige "Authorization: Bearer <token>" en todas las rutas /api/** (menos /api/auth/**).
// Deja en la petición el id y el rol del usuario para que los controladores los usen.
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtService jwtService;

    public AuthInterceptor(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String cabecera = request.getHeader("Authorization");
        if (cabecera == null || !cabecera.startsWith("Bearer ")) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Falta el token de sesión");
            return false;
        }

        try {
            Claims datos = jwtService.validar(cabecera.substring(7).trim());
            request.setAttribute("uid", Long.valueOf(datos.getSubject()));
            request.setAttribute("rol", datos.get("rol", String.class));
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token inválido o vencido");
            return false;
        }
    }
}
