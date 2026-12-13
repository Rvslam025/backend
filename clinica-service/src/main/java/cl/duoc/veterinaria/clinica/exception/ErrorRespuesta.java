package cl.duoc.veterinaria.clinica.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;


@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorRespuesta(LocalDateTime fecha, int estado, String error, String mensaje, Map<String, String> campos) {

    public static ErrorRespuesta de(int estado, String error, String mensaje) {
        return new ErrorRespuesta(LocalDateTime.now(), estado, error, mensaje, null);
    }
}
