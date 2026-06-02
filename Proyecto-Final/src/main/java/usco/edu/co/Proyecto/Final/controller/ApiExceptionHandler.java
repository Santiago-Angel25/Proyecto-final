package usco.edu.co.Proyecto.Final.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Transforma errores de validacion y de negocio en respuestas HTTP comprensibles.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /**
     * Devuelve una respuesta clara cuando una solicitud contiene datos invalidos.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> errores = new LinkedHashMap<>();

        exception.getBindingResult().getFieldErrors().forEach(error ->
                errores.put(error.getField(), error.getDefaultMessage())
        );

        exception.getBindingResult().getGlobalErrors().forEach(error ->
                errores.put(error.getObjectName(), error.getDefaultMessage())
        );

        return ResponseEntity.badRequest().body(Map.of(
                "message", "Datos invalidos",
                "errors", errores
        ));
    }

    /**
     * Convierte una excepcion controlada del negocio en una respuesta HTTP legible.
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> handleResponseStatus(ResponseStatusException exception) {
        return ResponseEntity.status(exception.getStatusCode()).body(Map.of(
                "message", exception.getReason() == null ? "Error en la solicitud" : exception.getReason()
        ));
    }

    /**
     * Informa cuando una operacion viola una restriccion de integridad de la base de datos.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> handleDataIntegrity(DataIntegrityViolationException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "message", "No se pudo guardar el pedido por un dato incompleto o inconsistente"
        ));
    }

    /**
     * Devuelve un mensaje controlado cuando ocurre un error no previsto.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleUnexpected(Exception exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "message", exception.getMessage() == null || exception.getMessage().isBlank()
                        ? "Error interno del servidor"
                        : exception.getMessage()
        ));
    }
}
