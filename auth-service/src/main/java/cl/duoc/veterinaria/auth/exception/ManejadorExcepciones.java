package cl.duoc.veterinaria.auth.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ManejadorExcepciones {

    private static final Logger bitacora = LoggerFactory.getLogger(ManejadorExcepciones.class);

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<ErrorRespuesta> credenciales(CredencialesInvalidasException excepcion) {
        return error(HttpStatus.UNAUTHORIZED, excepcion.getMessage());
    }

    @ExceptionHandler(AccesoDenegadoException.class)
    public ResponseEntity<ErrorRespuesta> accesoDenegado(AccesoDenegadoException excepcion) {
        return error(HttpStatus.FORBIDDEN, excepcion.getMessage());
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorRespuesta> noEncontrado(RecursoNoEncontradoException excepcion) {
        return error(HttpStatus.NOT_FOUND, excepcion.getMessage());
    }

    @ExceptionHandler(CorreoYaRegistradoException.class)
    public ResponseEntity<ErrorRespuesta> correoDuplicado(CorreoYaRegistradoException excepcion) {
        return error(HttpStatus.CONFLICT, excepcion.getMessage());
    }

    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<ErrorRespuesta> conflicto(ConflictoException excepcion) {
        return error(HttpStatus.CONFLICT, excepcion.getMessage());
    }

    @ExceptionHandler(DemasiadosIntentosException.class)
    public ResponseEntity<ErrorRespuesta> demasiadosIntentos(DemasiadosIntentosException excepcion) {
        return error(HttpStatus.TOO_MANY_REQUESTS, excepcion.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorRespuesta> validacion(MethodArgumentNotValidException excepcion) {
        Map<String, String> campos = new LinkedHashMap<>();
        excepcion.getBindingResult().getFieldErrors()
                .forEach(errorCampo -> campos.putIfAbsent(errorCampo.getField(), errorCampo.getDefaultMessage()));
        return ResponseEntity.badRequest().body(
                new ErrorRespuesta(LocalDateTime.now(), 400, "Bad Request", "Datos inválidos", campos));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorRespuesta> jsonInvalido(HttpMessageNotReadableException excepcion) {
        return error(HttpStatus.BAD_REQUEST, "El cuerpo de la solicitud no es válido. Revisa el formato y los valores");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorRespuesta> parametroInvalido(MethodArgumentTypeMismatchException excepcion) {
        return error(HttpStatus.BAD_REQUEST, "El parámetro '" + excepcion.getName() + "' no es válido");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorRespuesta> rutaNoEncontrada(NoResourceFoundException excepcion) {
        return error(HttpStatus.NOT_FOUND, "Ruta no encontrada");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorRespuesta> metodoNoPermitido(HttpRequestMethodNotSupportedException excepcion) {
        return error(HttpStatus.METHOD_NOT_ALLOWED, "Método " + excepcion.getMethod() + " no permitido en esta ruta");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorRespuesta> errorInterno(Exception excepcion) {
        bitacora.error("Error no controlado", excepcion);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor");
    }

    private ResponseEntity<ErrorRespuesta> error(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado)
                .body(ErrorRespuesta.de(estado.value(), estado.getReasonPhrase(), mensaje));
    }
}
