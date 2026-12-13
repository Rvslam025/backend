package cl.duoc.veterinaria.clinica.dto;

import cl.duoc.veterinaria.clinica.model.Atencion;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AtencionRespuesta(Long id, Long mascotaId, Long citaId, LocalDate fecha, String motivo,
                                String diagnostico, String tratamiento, String medicamentos, BigDecimal peso,
                                LocalDate proximoControl, String registradaPor) {

    public static AtencionRespuesta desde(Atencion a) {
        return new AtencionRespuesta(a.getId(), a.getMascota().getId(), a.getCitaId(), a.getFecha(), a.getMotivo(),
                a.getDiagnostico(), a.getTratamiento(), a.getMedicamentos(), a.getPeso(), a.getProximoControl(),
                a.getRegistradaPor());
    }
}
