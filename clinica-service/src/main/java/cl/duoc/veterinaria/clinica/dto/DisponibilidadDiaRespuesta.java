package cl.duoc.veterinaria.clinica.dto;

public record DisponibilidadDiaRespuesta(String fecha, int bloques, int ocupados, int libres, boolean critico) {
}
