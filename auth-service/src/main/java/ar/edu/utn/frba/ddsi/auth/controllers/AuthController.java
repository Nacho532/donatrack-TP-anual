package ar.edu.utn.frba.ddsi.auth.controllers;

import ar.edu.utn.frba.ddsi.auth.dto.request.LoginRequestDTO;
import ar.edu.utn.frba.ddsi.auth.dto.response.LoginResponseDTO;
import ar.edu.utn.frba.ddsi.auth.dto.request.RequestDTO;
import ar.edu.utn.frba.ddsi.auth.services.AuthService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@AllArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private AuthService service;

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/register/donante")
    public LoginResponseDTO registrarDonante(@Valid @RequestBody RequestDTO request){
        return service.crearDonante(request);
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/register/beneficiaria")
    public LoginResponseDTO registrarBeneficiaria(@Valid @RequestBody RequestDTO request){
        return service.crearBeneficiaria(request);
    }

    @ResponseStatus(HttpStatus.OK)
    @PostMapping("/login")
    public LoginResponseDTO login(@Valid @RequestBody LoginRequestDTO request){
        return service.loggearUsuario(request);
    }

    @GetMapping("/me")
    public Map<String, String> me() {
        String mail = SecurityContextHolder.getContext().getAuthentication().getName();
        return Map.of("mail", mail);
    }
}
