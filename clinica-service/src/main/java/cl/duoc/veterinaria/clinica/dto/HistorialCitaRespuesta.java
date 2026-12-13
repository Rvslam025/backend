package cl.duoc.veterinaria.clinica.dto;

import cl.duoc.veterinaria.clinica.model.CitaHistorial;

import java.time.LocalDateTime;

public record HistorialCitaRespuesta(String estado, String fecha, String hora, String detalle,
                                     String registradoPor, LocalDateTime registradoEn) {

    public static HistorialCitaRespuesta desde(CitaHistorial h) {
        return new HistorialCitaRespuesta(h.getEstado().name().toLowerCase(), h.getFecha().toString(),
                h.getHora().toString(), h.getDetalle(), h.getRegistradoPor(), h.getRegistradoEn());
    }
}
