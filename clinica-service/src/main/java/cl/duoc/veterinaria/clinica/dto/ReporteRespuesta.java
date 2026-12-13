package cl.duoc.veterinaria.clinica.dto;

import java.util.List;

public record ReporteRespuesta(String desde, String hasta, long total, List<ConteoRespuesta> porDia,
                               List<ConteoRespuesta> detalle) {
}
