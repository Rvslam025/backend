package cl.duoc.veterinaria.clinica.dto;

import java.util.List;

public record HistorialClinicoRespuesta(MascotaRespuesta mascota, List<AtencionRespuesta> atenciones,
                                        List<VacunaRespuesta> vacunas, List<CitaRespuesta> citas) {
}
