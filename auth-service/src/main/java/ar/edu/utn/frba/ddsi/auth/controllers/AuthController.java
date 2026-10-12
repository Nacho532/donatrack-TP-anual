package ar.edu.utn.frba.ddsi.auth.controllers;

import ar.edu.utn.frba.ddsi.auth.dto.request.LoginRequestDTO;
import ar.edu.utn.frba.ddsi.auth.dto.request.RequestDTO;
import ar.edu.utn.frba.ddsi.auth.dto.response.ResponseDTO;
import ar.edu.utn.frba.ddsi.auth.services.AuthService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private AuthService service;

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/register/donante")
    public ResponseDTO registrarDonante(@Valid @RequestBody RequestDTO request){
        return service.crearDonante(request);
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/register/beneficiaria")
    public ResponseDTO registrarBeneficiaria(@Valid @RequestBody RequestDTO request){
        return service.crearBeneficiaria(request);
    }

    @ResponseStatus(HttpStatus.OK)
    @PostMapping("/register/beneficiaria")
    public ResponseDTO registrarBeneficiaria(@Valid @RequestBody LoginRequestDTO request){
        return service.crearBeneficiaria(request);
    }
}
