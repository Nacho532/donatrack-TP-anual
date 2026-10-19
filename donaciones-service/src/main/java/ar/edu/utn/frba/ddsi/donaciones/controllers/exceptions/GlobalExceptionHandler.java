package ar.edu.utn.frba.ddsi.donaciones.controllers.exceptions;

import ar.edu.utn.frba.ddsi.donaciones.dto.ErrorResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. Manejo de 404: Cuando no existe la entidad en la base de datos
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleResourceNotFound(ResourceNotFoundException ex) {
        return new ErrorResponse(
                "RESOURCE_NOT_FOUND",
                ex.getMessage(),
                LocalDateTime.now()
        );
    }

    // 2. Manejo de 400 (Spring): Cuando el cliente no envía el JSON en absoluto o está roto
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        return new ErrorResponse(
                "BAD_REQUEST",
                "El cuerpo de la petición (JSON) es obligatorio o está mal formado",
                LocalDateTime.now()
        );
    }

    // 3. Manejo de 400 (Tus Reglas de Negocio): Cuando el JSON llega, pero tus validaciones de Java lo rechazan
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST) // También es una petición incorrecta (400)
    public ErrorResponse handleBusinessException(BusinessException ex) {
        return new ErrorResponse(
                "BUSINESS_RULE_VIOLATION", // Código de error de negocio
                ex.getMessage(),           // Mostrará "El body del registrante es obligatorio" u otro que lances
                LocalDateTime.now()
        );
    }
}