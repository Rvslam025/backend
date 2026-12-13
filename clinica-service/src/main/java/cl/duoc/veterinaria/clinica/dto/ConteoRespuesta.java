package cl.duoc.veterinaria.clinica.dto;

public record ConteoRespuesta(String etiqueta, long cantidad) {

    public static ConteoRespuesta desde(Object[] fila) {
        return new ConteoRespuesta(String.valueOf(fila[0]), ((Number) fila[1]).longValue());
    }
}
