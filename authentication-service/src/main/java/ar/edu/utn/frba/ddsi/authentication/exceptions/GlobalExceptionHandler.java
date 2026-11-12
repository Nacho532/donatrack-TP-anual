package ar.edu.utn.frba.ddsi.authentication.exceptions;

import ar.edu.utn.frba.ddsi.authentication.dto.response.ErrorResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/** Traduce las excepciones a respuestas HTTP con un cuerpo uniforme {codigo, mensaje}. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EmailYaRegistradoException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse emailYaRegistrado(EmailYaRegistradoException e) {
        return new ErrorResponse("EMAIL_YA_REGISTRADO", e.getMessage());
    }

    @ExceptionHandler(CredencialesInvalidasException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorResponse credencialesInvalidas(CredencialesInvalidasException e) {
        return new ErrorResponse("CREDENCIALES_INVALIDAS", e.getMessage());
    }

    @ExceptionHandler(RolNoPermitidoException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse rolNoPermitido(RolNoPermitidoException e) {
        return new ErrorResponse("ROL_NO_PERMITIDO", e.getMessage());
    }

    @ExceptionHandler(AccesoDenegadoException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorResponse accesoDenegado(AccesoDenegadoException e) {
        return new ErrorResponse("ACCESO_DENEGADO", e.getMessage());
    }

    @ExceptionHandler(BajaNoPermitidaException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorResponse bajaNoPermitida(BajaNoPermitidaException e) {
        return new ErrorResponse("BAJA_NO_PERMITIDA", e.getMessage());
    }

    @ExceptionHandler(CuentaNoEncontradaException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse cuentaNoEncontrada(CuentaNoEncontradaException e) {
        return new ErrorResponse("CUENTA_NO_ENCONTRADA", e.getMessage());
    }

    @ExceptionHandler(PasswordActualIncorrectaException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse passwordActualIncorrecta(PasswordActualIncorrectaException e) {
        return new ErrorResponse("PASSWORD_ACTUAL_INCORRECTA", e.getMessage());
    }

    @ExceptionHandler(OperacionNoPermitidaException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse operacionNoPermitida(OperacionNoPermitidaException e) {
        return new ErrorResponse("OPERACION_NO_PERMITIDA", e.getMessage());
    }

    /** Respaldo: cualquier otra violación de una restricción de la base (por ejemplo, un índice único). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse conflictoDeDatos(DataIntegrityViolationException e) {
        return new ErrorResponse("CONFLICTO_DE_DATOS", "Los datos entran en conflicto con un registro existente.");
    }

    /** Falla alguna validación del DTO (@NotBlank, @Email, @Size...). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse datosInvalidos(MethodArgumentNotValidException e) {
        String mensaje = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining(" "));
        return new ErrorResponse("DATOS_INVALIDOS", mensaje);
    }

    /** JSON mal formado o un valor que no existe en el enum Rol. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse cuerpoIlegible(HttpMessageNotReadableException e) {
        return new ErrorResponse("CUERPO_INVALIDO", "El cuerpo de la solicitud no es válido. Roles posibles: DONANTE, ENTIDAD (registro) o ADMIN, CHOFER (cuentas internas).");
    }
}
