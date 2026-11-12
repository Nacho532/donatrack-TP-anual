package ar.edu.utn.frba.ddsi.authentication.controllers;

import ar.edu.utn.frba.ddsi.authentication.dto.request.CambioPasswordRequest;
import ar.edu.utn.frba.ddsi.authentication.security.TokenInterceptor;
import ar.edu.utn.frba.ddsi.authentication.services.MiCuentaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** La cuenta del token (cualquier rol): no recibe ids, así nadie puede tocar una cuenta ajena. */
@RestController
@RequestMapping("/auth/mi-cuenta")
public class MiCuentaController {

    private final MiCuentaService miCuentaService;

    public MiCuentaController(MiCuentaService miCuentaService) {
        this.miCuentaService = miCuentaService;
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarPassword(@RequestAttribute(TokenInterceptor.USUARIO_ID) String usuarioId,
                                @Valid @RequestBody CambioPasswordRequest request) {
        miCuentaService.cambiarPassword(UUID.fromString(usuarioId), request);
    }
}
