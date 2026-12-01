package com.example.carabinerosapi.dto;


public final class Dtos {

    private Dtos() { }

    // --- Autenticación ---
    public record RegistroRequest(String usuario, String clave, String nombreCompleto,
                                  String rol, String asignatura) { }

    public record LoginRequest(String usuario, String clave) { }

    public record AuthResponse(String token, Long id, String usuario, String nombreCompleto,
                               String rol, String asignatura) { }

    // --- Materiales ---
    public record MaterialRequest(String asignatura, String unidad, String titulo, String tipo) { }

    public record MaterialResponse(Long id, String asignatura, String unidad, String titulo, String tipo) { }

    // --- Consultas ---
    public record ConsultaRequest(String asignatura, String unidad, String asunto, String mensaje) { }

    public record RespuestaRequest(String respuesta) { }

    public record ConsultaResponse(Long id, String estudianteNombre, String asignatura, String unidad,
                                   String asunto, String mensaje, String respuesta, String estado) { }
}
