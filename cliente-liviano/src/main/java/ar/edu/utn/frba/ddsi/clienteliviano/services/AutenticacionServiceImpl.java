package ar.edu.utn.frba.ddsi.clienteliviano.services;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.AuthLoginResponse;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.Rol;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.SesionUsuario;
import ar.edu.utn.frba.ddsi.clienteliviano.exceptions.AutenticacionNoDisponibleException;
import ar.edu.utn.frba.ddsi.clienteliviano.exceptions.CredencialesInvalidasException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.HashMap;
import java.util.Map;

@Service
public class AutenticacionServiceImpl implements AutenticacionService {

    private final RestClient restClient;

    public AutenticacionServiceImpl(@Value("${auth.service.url}") String authServiceUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(authServiceUrl)
                .build();
    }

    @Override
    public SesionUsuario iniciarSesion(String email, String password, boolean recordar) {
        Map<String, String> body = Map.of("mail", email.trim(), "password", password);
        try {
            AuthLoginResponse resp = restClient.post()
                    .uri("/auth/login")
                    .body(body)
                    .retrieve()
                    .body(AuthLoginResponse.class);
            return new SesionUsuario(resp.token(), mapearRol(resp.rol()), resp.usuarioId(), null);
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 401) {
                throw new CredencialesInvalidasException("El correo o la contraseña no son correctos.");
            }
            throw new AutenticacionNoDisponibleException("No se pudo iniciar sesión.");
        } catch (RestClientException e) {
            throw new AutenticacionNoDisponibleException("No se pudo conectar con el servicio de autenticación.");
        }
    }

    @Override
    public void registrarUsuario(String email, String password, Rol rol, Long usuarioId) {
        String ruta = switch (rol) {
            case DONANTE -> "/auth/register/donante";
            case ENTIDAD -> "/auth/register/beneficiaria";
            case ADMINISTRADOR -> throw new AutenticacionNoDisponibleException("No se puede registrar un administrador.");
        };

        Map<String, Object> body = new HashMap<>();
        body.put("mail", email.trim());
        body.put("password", password);
        body.put("usuarioId", usuarioId);

        try {
            restClient.post()
                    .uri(ruta)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            throw new CredencialesInvalidasException("El correo ya está registrado en el sistema de autenticación.");
        } catch (RestClientException e) {
            throw new AutenticacionNoDisponibleException("No se pudo conectar con el servicio de autenticación.");
        }
    }

    private Rol mapearRol(String rol) {
        return switch (rol) {
            case "DONANTE" -> Rol.DONANTE;
            case "BENEFICIARIA" -> Rol.ENTIDAD;
            case "ADMIN" -> Rol.ADMINISTRADOR;
            default -> throw new AutenticacionNoDisponibleException("Rol desconocido: " + rol);
        };
    }
}
