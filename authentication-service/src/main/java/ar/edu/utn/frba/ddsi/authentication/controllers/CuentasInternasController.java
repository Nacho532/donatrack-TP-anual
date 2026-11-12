package ar.edu.utn.frba.ddsi.authentication.controllers;

import ar.edu.utn.frba.ddsi.authentication.dto.request.CuentaInternaRequest;
import ar.edu.utn.frba.ddsi.authentication.dto.response.CuentaInternaResponse;
import ar.edu.utn.frba.ddsi.authentication.models.enums.Rol;
import ar.edu.utn.frba.ddsi.authentication.security.TokenInterceptor;
import ar.edu.utn.frba.ddsi.authentication.services.CuentaInternaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/** Cuentas de administración y de choferes (P35). Solo ADMIN (TokenInterceptor). */
@RestController
@RequestMapping("/auth/cuentas-internas")
public class CuentasInternasController {

    private final CuentaInternaService cuentaInternaService;

    public CuentasInternasController(CuentaInternaService cuentaInternaService) {
        this.cuentaInternaService = cuentaInternaService;
    }

    @GetMapping
    public List<CuentaInternaResponse> listar(@RequestParam(name = "rol", required = false) Rol rol) {
        return cuentaInternaService.listar(rol);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CuentaInternaResponse crear(@Valid @RequestBody CuentaInternaRequest request) {
        return cuentaInternaService.crear(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable UUID id, @RequestAttribute(TokenInterceptor.USUARIO_ID) String solicitante) {
        cuentaInternaService.eliminar(id, UUID.fromString(solicitante));
    }
}
