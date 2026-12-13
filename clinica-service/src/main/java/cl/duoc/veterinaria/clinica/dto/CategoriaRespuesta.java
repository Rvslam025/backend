package cl.duoc.veterinaria.clinica.dto;

import cl.duoc.veterinaria.clinica.model.Categoria;

public record CategoriaRespuesta(Integer id, String nombre, String descripcion, boolean activa, long cantidadServicios) {

    public static CategoriaRespuesta desde(Categoria c, long cantidadServicios) {
        return new CategoriaRespuesta(c.getId(), c.getNombre(), c.getDescripcion(), c.isActiva(), cantidadServicios);
    }
}
