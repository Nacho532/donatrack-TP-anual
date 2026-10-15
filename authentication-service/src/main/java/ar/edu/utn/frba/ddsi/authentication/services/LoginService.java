package ar.edu.utn.frba.ddsi.authentication.services;

import ar.edu.utn.frba.ddsi.authentication.dto.request.LoginRequest;
import ar.edu.utn.frba.ddsi.authentication.dto.response.LoginResponse;

public interface LoginService {

    LoginResponse login(LoginRequest request);
}
