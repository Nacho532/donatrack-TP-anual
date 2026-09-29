package ar.edu.utn.frba.ddsi.notificaciones.controllers;

import ar.edu.utn.frba.ddsi.notificaciones.dto.ErrorResponse;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.DatoInvalidoException;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.TransicionInvalidaException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  // Datos de entrada inválidos (texto vacío, medio sin notificador, etc.) -> 400
  @ExceptionHandler(DatoInvalidoException.class)
  public ResponseEntity<ErrorResponse> handleDatoInvalido(DatoInvalidoException e) {
    return error(HttpStatus.BAD_REQUEST, "DATO_INVALIDO", e.getMessage());
  }

  // JSON mal formado, enum inexistente o una validación del constructor de un record -> 400
  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ErrorResponse> handleCuerpoInvalido(HttpMessageNotReadableException e) {
    DatoInvalidoException causa = buscarCausa(e, DatoInvalidoException.class);
    String mensaje = causa != null
        ? causa.getMessage()
        : "El cuerpo de la solicitud no es un JSON válido o tiene valores no admitidos.";
    return error(HttpStatus.BAD_REQUEST, "DATO_INVALIDO", mensaje);
  }

  // Parámetro de URL con tipo incorrecto, por ejemplo /destinatarios/FAX/1 -> 400
  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<ErrorResponse> handleTipoIncorrecto(MethodArgumentTypeMismatchException e) {
    return error(HttpStatus.BAD_REQUEST, "DATO_INVALIDO",
        "Valor no válido para '" + e.getName() + "': " + e.getValue());
  }

  @ExceptionHandler(MissingServletRequestParameterException.class)
  public ResponseEntity<ErrorResponse> handleParametroFaltante(MissingServletRequestParameterException e) {
    return error(HttpStatus.BAD_REQUEST, "DATO_INVALIDO", "Falta el parámetro '" + e.getParameterName() + "'.");
  }

  @ExceptionHandler(RecursoNoEncontradoException.class)
  public ResponseEntity<ErrorResponse> handleNoEncontrado(RecursoNoEncontradoException e) {
    return error(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", e.getMessage());
  }

  @ExceptionHandler(NoResourceFoundException.class)
  public ResponseEntity<ErrorResponse> handleRutaInexistente(NoResourceFoundException e) {
    return error(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", "No existe el recurso " + e.getResourcePath() + ".");
  }

  // Transición de estado inválida -> 409 (conflicto con el estado actual del recurso)
  @ExceptionHandler(TransicionInvalidaException.class)
  public ResponseEntity<ErrorResponse> handleTransicionInvalida(TransicionInvalidaException e) {
    return error(HttpStatus.CONFLICT, "TRANSICION_INVALIDA", e.getMessage());
  }

  // Restricción de la base (por ejemplo, un contacto duplicado en paralelo) -> 409
  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ErrorResponse> handleIntegridad(DataIntegrityViolationException e) {
    log.warn("Violación de integridad: {}", e.getMostSpecificCause().getMessage());
    return error(HttpStatus.CONFLICT, "CONFLICTO", "La operación entra en conflicto con datos existentes.");
  }

  // Cualquier otra cosa no prevista -> 500 (y queda en el log para poder diagnosticarla)
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleGenerico(Exception e) {
    log.error("Error no previsto", e);
    return error(HttpStatus.INTERNAL_SERVER_ERROR, "ERROR_INTERNO", "Ocurrió un error inesperado.");
  }

  private static ResponseEntity<ErrorResponse> error(HttpStatus status, String codigo, String mensaje) {
    return ResponseEntity.status(status).body(new ErrorResponse(codigo, mensaje));
  }

  private static <T extends Throwable> T buscarCausa(Throwable t, Class<T> tipo) {
    for (Throwable actual = t; actual != null; actual = actual.getCause()) {
      if (tipo.isInstance(actual)) {
        return tipo.cast(actual);
      }
      if (actual.getCause() == actual) {
        break;
      }
    }
    return null;
  }
}
