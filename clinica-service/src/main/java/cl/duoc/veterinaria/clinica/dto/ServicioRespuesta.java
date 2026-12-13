package cl.duoc.veterinaria.clinica.dto;

import cl.duoc.veterinaria.clinica.model.Servicio;

public record ServicioRespuesta(String codigo, Integer categoriaId, String categoria, String nombre, String especie,
                               String duracion, Integer precio, String observaciones, boolean destacado) {

    public static ServicioRespuesta desde(Servicio s) {
        return new ServicioRespuesta(s.getCodigo(), s.getCategoria().getId(), s.getCategoria().getNombre(),
                s.getNombre(), s.getEspecie(), s.getDuracion(), s.getPrecio(), s.getObservaciones(), s.isDestacado());
    }
}
