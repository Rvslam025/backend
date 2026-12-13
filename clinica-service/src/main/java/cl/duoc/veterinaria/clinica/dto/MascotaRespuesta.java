package cl.duoc.veterinaria.clinica.dto;

import cl.duoc.veterinaria.clinica.model.Mascota;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MascotaRespuesta(Long id, Long duenoId, String duenoNombre, String nombre, String especie,
                               String raza, String sexo, LocalDate fechaNacimiento, BigDecimal peso,
                               boolean activa, LocalDate fechaRegistro) {

    public static MascotaRespuesta desde(Mascota m) {
        return new MascotaRespuesta(m.getId(), m.getDuenoId(), m.getDuenoNombre(), m.getNombre(), m.getEspecie(),
                m.getRaza(), m.getSexo(), m.getFechaNacimiento(), m.getPeso(), m.isActiva(), m.getFechaRegistro());
    }
}
