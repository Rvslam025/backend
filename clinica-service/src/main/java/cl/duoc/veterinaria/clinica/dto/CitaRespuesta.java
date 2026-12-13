package cl.duoc.veterinaria.clinica.dto;

import cl.duoc.veterinaria.clinica.model.Cita;

import java.time.LocalDateTime;

public record CitaRespuesta(Long id, String comprobante, Long clienteId, String clienteNombre, Long mascotaId,
                            String mascota, String codigoServicio, String servicio, String motivo, String fecha,
                            String hora, Integer precio, String estado, LocalDateTime creadaEn) {

    public static CitaRespuesta desde(Cita c) {
        return new CitaRespuesta(c.getId(), c.getComprobante(), c.getClienteId(), c.getClienteNombre(),
                c.getPaciente() == null ? null : c.getPaciente().getId(), c.getMascota(),
                c.getServicio().getCodigo(), c.getServicio().getNombre(), c.getMotivo(),
                c.getFecha().toString(), c.getHora().toString(),
                c.getPrecio(), c.getEstado().name().toLowerCase(), c.getCreadaEn());
    }
}
