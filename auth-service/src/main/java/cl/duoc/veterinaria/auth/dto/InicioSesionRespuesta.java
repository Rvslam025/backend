package cl.duoc.veterinaria.auth.dto;

public record InicioSesionRespuesta(String token, String tipo, long expiraEnSegundos, UsuarioRespuesta usuario) {}