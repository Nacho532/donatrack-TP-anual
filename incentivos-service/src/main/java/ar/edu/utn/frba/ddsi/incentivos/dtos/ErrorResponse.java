package ar.edu.utn.frba.ddsi.incentivos.dtos;

/** Mismo formato de error que el resto de los servicios: {errorCode, message}. */
public record ErrorResponse(String errorCode, String message) {}
