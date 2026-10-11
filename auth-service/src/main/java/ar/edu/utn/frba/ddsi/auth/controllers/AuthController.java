package ar.edu.utn.frba.ddsi.auth.controllers;

import ar.edu.utn.frba.ddsi.auth.dto.request.RequestDTO;
import ar.edu.utn.frba.ddsi.auth.services.AuthService;
import ar.edu.utn.frba.ddsi.auth.services.RegisterService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@AllArgsConstructor
public class AuthController {

    private AuthService service;

    @PostMapping("/auth/register")
    public asfasfasfsaf registrarUsuario(RequestDTO request){
        return service.crearUsuario(request);
    }
}
