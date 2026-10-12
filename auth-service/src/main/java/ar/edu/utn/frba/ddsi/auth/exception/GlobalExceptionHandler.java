package ar.edu.utn.frba.ddsi.auth.exception;

import ar.edu.utn.frba.ddsi.auth.exception.MailYaRegistradoException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MailYaRegistradoException.class)
    public ResponseEntity<Map<String, String>> manejarMailDuplicado(MailYaRegistradoException e) {
        return ResponseEntity
                .status(409)
                .body(Map.of("El Mail solicitado ya se encuentra en uso", e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> manejarValidacion(MethodArgumentNotValidException e) {
        Map<String, String> errores = new HashMap<>();
        e.getBindingResult().getFieldErrors().forEach(error ->
                errores.put(error.getField(), error.getDefaultMessage())
        );
        return ResponseEntity.badRequest().body(errores);
    }

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<Map<String, String>> manejarCredencialesInvalidas(CredencialesInvalidasException e) {
        return ResponseEntity
                .status(401)
                .body(Map.of("Credenciales invalidas", e.getMessage()));
    }


}