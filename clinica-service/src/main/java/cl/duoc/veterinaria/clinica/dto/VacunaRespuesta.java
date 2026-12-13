package cl.duoc.veterinaria.clinica.dto;

import cl.duoc.veterinaria.clinica.model.Vacuna;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record VacunaRespuesta(Long id, Long mascotaId, String mascota, String duenoNombre, String nombre,
                              LocalDate fechaAplicacion, LocalDate fechaVencimiento, long diasParaVencer) {

    public static VacunaRespuesta desde(Vacuna v, LocalDate hoy) {
        return new VacunaRespuesta(v.getId(), v.getMascota().getId(), v.getMascota().getNombre(),
                v.getMascota().getDuenoNombre(), v.getNombre(), v.getFechaAplicacion(), v.getFechaVencimiento(),
                ChronoUnit.DAYS.between(hoy, v.getFechaVencimiento()));
    }
}
