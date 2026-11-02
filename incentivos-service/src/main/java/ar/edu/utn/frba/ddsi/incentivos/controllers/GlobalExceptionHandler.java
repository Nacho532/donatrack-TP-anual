package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dtos.ErrorResponse;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.DatoInvalidoException;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.RecursoNoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Errores con el mismo formato que el resto de los servicios: {errorCode, message}. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse noEncontrado(RecursoNoEncontradoException e) {
        return new ErrorResponse("NO_ENCONTRADO", e.getMessage());
    }

    @ExceptionHandler(DatoInvalidoException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse datoInvalido(DatoInvalidoException e) {
        return new ErrorResponse("DATO_INVALIDO", e.getMessage());
    }

    /** Un id o un número que no es número (/donantes/abc, ?meses=x). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse tipoInvalido(MethodArgumentTypeMismatchException e) {
        return new ErrorResponse("DATO_INVALIDO", "El valor '" + e.getValue() + "' no es válido para " + e.getName() + ".");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse cuerpoIlegible(HttpMessageNotReadableException e) {
        return new ErrorResponse("CUERPO_INVALIDO", "El cuerpo de la solicitud no es válido.");
    }
}
