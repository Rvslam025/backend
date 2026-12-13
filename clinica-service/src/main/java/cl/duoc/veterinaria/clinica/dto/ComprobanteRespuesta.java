package cl.duoc.veterinaria.clinica.dto;

import java.util.List;

public record ComprobanteRespuesta(CitaRespuesta cita, String especie, List<HistorialCitaRespuesta> historial) {
}
