package ar.edu.utn.frba.ddsi.authentication.controllers;

import ar.edu.utn.frba.ddsi.authentication.dto.request.LoginRequest;
import ar.edu.utn.frba.ddsi.authentication.dto.request.RegistroRequest;
import ar.edu.utn.frba.ddsi.authentication.dto.response.LoginResponse;
import ar.edu.utn.frba.ddsi.authentication.dto.response.UsuarioResponse;
import ar.edu.utn.frba.ddsi.authentication.services.LoginService;
import ar.edu.utn.frba.ddsi.authentication.services.RegistroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final RegistroService registroService;
    private final LoginService loginService;

    public AuthController(RegistroService registroService, LoginService loginService) {
        this.registroService = registroService;
        this.loginService = loginService;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest request) {
        return registroService.registrar(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return loginService.login(request);
    }

    /**
     * Compensación del registro: el SSR lo llama si donaciones rechaza el perfil.
     * Es interno: exige el header X-Clave-Interna (ClaveInternaInterceptor) y solo borra cuentas
     * DONANTE o ENTIDAD.
     */
    @DeleteMapping("/usuarios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable UUID id) {
        registroService.eliminar(id);
    }
}
