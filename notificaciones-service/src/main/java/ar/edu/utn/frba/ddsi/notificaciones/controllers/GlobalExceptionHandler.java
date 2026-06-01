package ar.edu.utn.frba.ddsi.notificaciones.controllers;

import ar.edu.utn.frba.ddsi.notificaciones.dto.ErrorResponse;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.DatoInvalidoException;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.TransicionInvalidaException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  // Datos de entrada inválidos (texto vacío, medio sin notificador, etc.) → 400
  @ExceptionHandler(DatoInvalidoException.class)
  public ResponseEntity<ErrorResponse> handleDatoInvalido(DatoInvalidoException e) {
    return ResponseEntity
        .status(HttpStatus.BAD_REQUEST)
        .body(new ErrorResponse("DATO_INVALIDO", e.getMessage()));
  }

  // Transición de estado inválida → 409 (conflicto con el estado actual del recurso)
  @ExceptionHandler(TransicionInvalidaException.class)
  public ResponseEntity<ErrorResponse> handleTransicionInvalida(TransicionInvalidaException e) {
    return ResponseEntity
        .status(HttpStatus.CONFLICT)
        .body(new ErrorResponse("TRANSICION_INVALIDA", e.getMessage()));
  }

  // Seguridad: cualquier otra cosa no prevista → 500
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleGenerico(Exception e) {
    return ResponseEntity
        .status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(new ErrorResponse("ERROR_INTERNO", "Ocurrió un error inesperado."));
  }
}